package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.admin.dto.AdminUserCreateRequest;
import com.chelios.game.admin.dto.AdminUserUpdateRequest;
import com.chelios.game.admin.dto.AdminUserVO;
import com.chelios.game.admin.security.AdminContext;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.AdminRole;
import com.chelios.game.common.entity.AdminUser;
import com.chelios.game.common.mapper.AdminRoleMapper;
import com.chelios.game.common.mapper.AdminUserMapper;
import com.chelios.game.common.mapper.AdminUserRoleMapper;
import com.chelios.game.common.util.Inputs;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 管理员账号管理。内置保护：不能停用/删除自己，不能移除最后一个超级管理员。
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final AdminUserMapper adminUserMapper;
    private final AdminRoleMapper adminRoleMapper;
    private final AdminUserRoleMapper adminUserRoleMapper;
    private final AdminAuthService adminAuthService;
    private final PasswordEncoder passwordEncoder;

    public PageResult<AdminUserVO> page(int pageNo, int pageSize, String keyword) {
        LambdaQueryWrapper<AdminUser> query = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            String value = keyword.trim();
            query.and(wrapper -> wrapper.like(AdminUser::getUsername, value)
                    .or().like(AdminUser::getRealName, value));
        }
        query.orderByDesc(AdminUser::getId);
        Page<AdminUser> page = adminUserMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);

        List<AdminUserVO> records = new ArrayList<>();
        for (AdminUser user : page.getRecords()) {
            List<Long> roleIds = adminUserRoleMapper.selectRoleIds(user.getId());
            List<String> roleNames = adminUserMapper.selectRoles(user.getId()).stream()
                    .map(AdminRole::getName).toList();
            records.add(new AdminUserVO(user, roleIds, roleNames));
        }
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    @Transactional
    public AdminUserVO create(AdminUserCreateRequest request) {
        String username = Inputs.requireUsername(request.username());
        if (adminUserMapper.selectByUsername(username) != null) {
            throw new BizException(ErrorCode.USERNAME_EXISTS, "管理员用户名已存在");
        }
        List<Long> roleIds = validateRoles(request.roleIds());

        AdminUser user = new AdminUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName() == null ? "" : request.realName().trim());
        user.setStatus(AdminUser.STATUS_NORMAL);
        adminUserMapper.insert(user);
        replaceRoles(user.getId(), roleIds);
        return new AdminUserVO(user, roleIds,
                adminUserMapper.selectRoles(user.getId()).stream().map(AdminRole::getName).toList());
    }

    @Transactional
    public void update(long userId, AdminUserUpdateRequest request) {
        AdminUser existing = adminUserMapper.selectById(userId);
        if (existing == null) {
            throw new BizException(ErrorCode.ADMIN_USER_NOT_FOUND);
        }
        AdminProfileGuard guard = new AdminProfileGuard(userId);

        AdminUser patch = new AdminUser();
        patch.setId(userId);
        boolean hasPatch = false;
        if (request.realName() != null) {
            patch.setRealName(request.realName().trim());
            hasPatch = true;
        }
        if (request.status() != null) {
            if (request.status() != AdminUser.STATUS_NORMAL && request.status() != AdminUser.STATUS_DISABLED) {
                throw new BizException(ErrorCode.PARAM_INVALID, "管理员状态不合法");
            }
            if (request.status() != AdminUser.STATUS_NORMAL && userId == AdminContext.require().id()) {
                throw new BizException(ErrorCode.PARAM_INVALID, "不能停用当前登录账号");
            }
            patch.setStatus(request.status());
            hasPatch = true;
        }
        if (request.roleIds() != null) {
            List<Long> roleIds = validateRoles(request.roleIds());
            guard.checkRoleRemoval(roleIds);
            if (hasPatch) {
                adminUserMapper.updateById(patch);
            }
            replaceRoles(userId, roleIds);
        } else if (hasPatch) {
            adminUserMapper.updateById(patch);
        }
        adminAuthService.invalidateProfile(userId);
    }

    @Transactional
    public void delete(long userId) {
        if (userId == AdminContext.require().id()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "不能删除当前登录账号");
        }
        AdminUser existing = adminUserMapper.selectById(userId);
        if (existing == null) {
            throw new BizException(ErrorCode.ADMIN_USER_NOT_FOUND);
        }
        new AdminProfileGuard(userId).checkDelete();
        adminUserRoleMapper.deleteByUserId(userId);
        adminUserMapper.deleteById(userId);
        adminAuthService.invalidateProfile(userId);
    }

    @Transactional
    public void resetPassword(long userId, String password) {
        if (adminUserMapper.selectById(userId) == null) {
            throw new BizException(ErrorCode.ADMIN_USER_NOT_FOUND);
        }
        AdminUser patch = new AdminUser();
        patch.setId(userId);
        patch.setPasswordHash(passwordEncoder.encode(password));
        adminUserMapper.updateById(patch);
    }

    private List<Long> validateRoles(List<Long> roleIds) {
        Set<Long> unique = new HashSet<>(roleIds == null ? List.of() : roleIds);
        if (unique.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "至少选择一个角色");
        }
        List<AdminRole> roles = adminRoleMapper.selectBatchIds(unique);
        if (roles.size() != unique.size()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "存在无效的角色");
        }
        return new ArrayList<>(unique);
    }

    private void replaceRoles(long userId, List<Long> roleIds) {
        adminUserRoleMapper.deleteByUserId(userId);
        for (Long roleId : roleIds) {
            adminUserRoleMapper.insert(userId, roleId);
        }
    }

    /**
     * 超级管理员保护逻辑。
     */
    private final class AdminProfileGuard {

        private final long userId;

        private AdminProfileGuard(long userId) {
            this.userId = userId;
        }

        void checkRoleRemoval(List<Long> newRoleIds) {
            AdminRole superRole = adminRoleMapper.selectOne(new LambdaQueryWrapper<AdminRole>()
                    .eq(AdminRole::getCode, SUPER_ADMIN));
            if (superRole == null) {
                return;
            }
            boolean wasSuper = adminUserRoleMapper.selectRoleIds(userId).contains(superRole.getId());
            boolean stillSuper = newRoleIds.contains(superRole.getId());
            if (wasSuper && !stillSuper) {
                ensureAnotherSuperAdmin(superRole.getId());
            }
        }

        void checkDelete() {
            AdminRole superRole = adminRoleMapper.selectOne(new LambdaQueryWrapper<AdminRole>()
                    .eq(AdminRole::getCode, SUPER_ADMIN));
            if (superRole == null) {
                return;
            }
            if (adminUserRoleMapper.selectRoleIds(userId).contains(superRole.getId())) {
                ensureAnotherSuperAdmin(superRole.getId());
            }
        }

        private void ensureAnotherSuperAdmin(long superRoleId) {
            long count = adminUserRoleMapper.countByRoleId(superRoleId);
            if (count <= 1) {
                throw new BizException(ErrorCode.PARAM_INVALID, "系统至少需要保留一个超级管理员");
            }
        }
    }
}
