package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.AdminUser;

import java.util.List;

public record AdminUserVO(AdminUser user, List<Long> roleIds, List<String> roleNames) {
}
