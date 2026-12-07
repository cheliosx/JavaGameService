package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AdminRolePermissionsRequest(
        @NotEmpty(message = "至少选择一个权限") List<Long> permissionIds) {
}
