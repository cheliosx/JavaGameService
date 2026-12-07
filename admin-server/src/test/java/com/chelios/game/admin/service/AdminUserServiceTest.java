package com.chelios.game.admin.service;

import com.chelios.game.admin.dto.AdminUserCreateRequest;
import com.chelios.game.admin.security.AdminContext;
import com.chelios.game.admin.security.AdminProfile;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.AdminRole;
import com.chelios.game.common.entity.AdminUser;
import com.chelios.game.common.mapper.AdminRoleMapper;
import com.chelios.game.common.mapper.AdminUserMapper;
import com.chelios.game.common.mapper.AdminUserRoleMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 后台管理员服务单元测试，覆盖重复用户名、无效角色、当前账号保护与最后一个超级管理员保护。
 */
@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private AdminUserMapper adminUserMapper;

    @Mock
    private AdminRoleMapper adminRoleMapper;

    @Mock
    private AdminUserRoleMapper adminUserRoleMapper;

    @Mock
    private AdminAuthService adminAuthService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminUserService adminUserService;

    @BeforeEach
    void setUp() {
        AdminContext.set(new AdminProfile(1L, "admin", "超级管理员",
                List.of("SUPER_ADMIN"), List.of("超级管理员"), Set.of("*")));
    }

    @AfterEach
    void tearDown() {
        AdminContext.clear();
    }

    @Test
    void createShouldRejectDuplicateUsername() {
        when(adminUserMapper.selectByUsername("newuser")).thenReturn(new AdminUser());

        BizException error = assertThrows(BizException.class, () -> adminUserService.create(
                new AdminUserCreateRequest("newuser", "password123", "新用户", List.of(4L))));

        assertEquals(ErrorCode.USERNAME_EXISTS, error.getErrorCode());
        verify(adminUserMapper, never()).insert(any());
    }

    @Test
    void createShouldRejectUnknownRole() {
        when(adminUserMapper.selectByUsername("newuser")).thenReturn(null);
        when(adminRoleMapper.selectBatchIds(any())).thenReturn(List.of());

        BizException error = assertThrows(BizException.class, () -> adminUserService.create(
                new AdminUserCreateRequest("newuser", "password123", "新用户", List.of(4L))));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(adminUserMapper, never()).insert(any());
    }

    @Test
    void createShouldPersistAdminAndBindRoles() {
        AdminRole role = new AdminRole();
        role.setId(4L);
        role.setName("客服");
        when(adminUserMapper.selectByUsername("newuser")).thenReturn(null);
        when(adminRoleMapper.selectBatchIds(any())).thenReturn(List.of(role));
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(adminUserMapper.insert(any())).thenAnswer(invocation -> {
            AdminUser inserted = invocation.getArgument(0);
            inserted.setId(5L);
            return 1;
        });
        when(adminUserMapper.selectRoles(5L)).thenReturn(List.of(role));

        adminUserService.create(new AdminUserCreateRequest("newuser", "password123", "新用户", List.of(4L)));

        verify(adminUserMapper).insert(any(AdminUser.class));
        verify(adminUserRoleMapper).insert(5L, 4L);
    }

    @Test
    void deleteShouldRejectCurrentAccount() {
        BizException error = assertThrows(BizException.class, () -> adminUserService.delete(1L));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(adminUserMapper, never()).deleteById(anyLong());
    }

    @Test
    void deleteShouldRejectLastSuperAdmin() {
        AdminUser target = new AdminUser();
        target.setId(2L);
        AdminRole superRole = new AdminRole();
        superRole.setId(1L);
        superRole.setCode("SUPER_ADMIN");
        when(adminUserMapper.selectById(2L)).thenReturn(target);
        when(adminRoleMapper.selectOne(any())).thenReturn(superRole);
        when(adminUserRoleMapper.selectRoleIds(2L)).thenReturn(List.of(1L));
        when(adminUserRoleMapper.countByRoleId(1L)).thenReturn(1L);

        BizException error = assertThrows(BizException.class, () -> adminUserService.delete(2L));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(adminUserMapper, never()).deleteById(anyLong());
    }
}
