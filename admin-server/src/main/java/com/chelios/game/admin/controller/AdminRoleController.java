package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.AdminRolePermissionsRequest;
import com.chelios.game.admin.dto.AdminRoleVO;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.AdminRoleService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.entity.AdminPermission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台角色接口，提供角色列表、权限点查询与角色权限配置。
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminRoleController {

    private final AdminRoleService adminRoleService;

    @GetMapping("/admin-roles")
    @RequirePermission("admin:role:view")
    public ApiResult<List<AdminRoleVO>> roles() {
        return ApiResult.ok(adminRoleService.list());
    }

    @GetMapping("/permissions")
    @RequirePermission("admin:role:view")
    public ApiResult<List<AdminPermission>> permissions() {
        return ApiResult.ok(adminRoleService.permissions());
    }

    @PutMapping("/admin-roles/{roleId}/permissions")
    @RequirePermission("admin:role:update")
    @OpLog(module = "权限", action = "配置角色权限")
    public ApiResult<Void> updatePermissions(@PathVariable long roleId,
                                             @Valid @RequestBody AdminRolePermissionsRequest request) {
        adminRoleService.updatePermissions(roleId, request.permissionIds());
        return ApiResult.ok();
    }
}
