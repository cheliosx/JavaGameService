package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 角色权限配置请求参数，携带需要绑定的权限点 ID 集合。
 */
public record AdminRolePermissionsRequest(
        @NotEmpty(message = "至少选择一个权限") List<Long> permissionIds) {
}
