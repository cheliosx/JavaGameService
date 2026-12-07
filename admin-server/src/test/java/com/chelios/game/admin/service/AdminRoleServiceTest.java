package com.chelios.game.admin.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.AdminPermission;
import com.chelios.game.common.entity.AdminRole;
import com.chelios.game.common.mapper.AdminPermissionMapper;
import com.chelios.game.common.mapper.AdminRoleMapper;
import com.chelios.game.common.mapper.AdminRolePermissionMapper;
import com.chelios.game.common.mapper.AdminUserRoleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 后台角色权限服务单元测试，覆盖超级管理员保护、无效权限点与权限重建。
 */
@ExtendWith(MockitoExtension.class)
class AdminRoleServiceTest {

    @Mock
    private AdminRoleMapper adminRoleMapper;

    @Mock
    private AdminPermissionMapper adminPermissionMapper;

    @Mock
    private AdminRolePermissionMapper adminRolePermissionMapper;

    @Mock
    private AdminUserRoleMapper adminUserRoleMapper;

    @Mock
    private AdminAuthService adminAuthService;

    @InjectMocks
    private AdminRoleService adminRoleService;

    @Test
    void superAdminPermissionsShouldBeImmutable() {
        AdminRole role = new AdminRole();
        role.setId(1L);
        role.setCode("SUPER_ADMIN");
        when(adminRoleMapper.selectById(1L)).thenReturn(role);

        BizException error = assertThrows(BizException.class,
                () -> adminRoleService.updatePermissions(1L, List.of(1L)));

        assertEquals(ErrorCode.PERMISSION_DENIED, error.getErrorCode());
        verify(adminRolePermissionMapper, never()).deleteByRoleId(anyLong());
    }

    @Test
    void unknownPermissionShouldBeRejected() {
        AdminRole role = new AdminRole();
        role.setId(2L);
        role.setCode("CS");
        when(adminRoleMapper.selectById(2L)).thenReturn(role);
        when(adminPermissionMapper.selectBatchIds(any())).thenReturn(List.of(permission(1L)));

        BizException error = assertThrows(BizException.class,
                () -> adminRoleService.updatePermissions(2L, List.of(1L, 2L)));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(adminRolePermissionMapper, never()).deleteByRoleId(anyLong());
    }

    @Test
    void updateShouldRebuildPermissionsAndInvalidateProfiles() {
        AdminRole role = new AdminRole();
        role.setId(2L);
        role.setCode("CS");
        when(adminRoleMapper.selectById(2L)).thenReturn(role);
        when(adminPermissionMapper.selectBatchIds(any())).thenReturn(List.of(permission(1L), permission(2L)));

        adminRoleService.updatePermissions(2L, List.of(1L, 2L));

        verify(adminRolePermissionMapper).deleteByRoleId(2L);
        verify(adminRolePermissionMapper).insert(2L, 1L);
        verify(adminRolePermissionMapper).insert(2L, 2L);
        verify(adminAuthService).invalidateProfiles();
    }

    private AdminPermission permission(long id) {
        AdminPermission permission = new AdminPermission();
        permission.setId(id);
        return permission;
    }
}
