package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chelios.game.admin.dto.AdminRoleVO;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.AdminPermission;
import com.chelios.game.common.entity.AdminRole;
import com.chelios.game.common.mapper.AdminPermissionMapper;
import com.chelios.game.common.mapper.AdminRoleMapper;
import com.chelios.game.common.mapper.AdminRolePermissionMapper;
import com.chelios.game.common.mapper.AdminUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminRoleService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final AdminRoleMapper adminRoleMapper;
    private final AdminPermissionMapper adminPermissionMapper;
    private final AdminRolePermissionMapper adminRolePermissionMapper;
    private final AdminUserRoleMapper adminUserRoleMapper;
    private final AdminAuthService adminAuthService;

    public List<AdminRoleVO> list() {
        return adminRoleMapper.selectList(new LambdaQueryWrapper<AdminRole>().orderByAsc(AdminRole::getId))
                .stream()
                .map(role -> new AdminRoleVO(role,
                        adminRolePermissionMapper.selectPermissionIds(role.getId()),
                        adminUserRoleMapper.countByRoleId(role.getId())))
                .toList();
    }

    public List<AdminPermission> permissions() {
        return adminPermissionMapper.selectList(new LambdaQueryWrapper<AdminPermission>()
                .orderByAsc(AdminPermission::getModule)
                .orderByAsc(AdminPermission::getSortOrder)
                .orderByAsc(AdminPermission::getId));
    }

    @Transactional
    public void updatePermissions(long roleId, List<Long> permissionIds) {
        AdminRole role = adminRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        if (SUPER_ADMIN.equals(role.getCode())) {
            throw new BizException(ErrorCode.PERMISSION_DENIED, "超级管理员权限固定为全部，不允许修改");
        }
        List<Long> distinct = permissionIds.stream().distinct().toList();
        List<AdminPermission> permissions = adminPermissionMapper.selectBatchIds(distinct);
        if (permissions.size() != distinct.size()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "存在无效的权限点");
        }
        adminRolePermissionMapper.deleteByRoleId(roleId);
        for (Long permissionId : distinct) {
            adminRolePermissionMapper.insert(roleId, permissionId);
        }
        adminAuthService.invalidateProfiles();
    }
}
