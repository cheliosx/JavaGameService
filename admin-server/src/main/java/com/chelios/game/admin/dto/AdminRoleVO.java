package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.AdminRole;

import java.util.List;

public record AdminRoleVO(AdminRole role, List<Long> permissionIds, long userCount) {
}
