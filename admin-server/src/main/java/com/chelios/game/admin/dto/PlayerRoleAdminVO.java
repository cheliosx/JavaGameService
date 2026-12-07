package com.chelios.game.admin.dto;

import java.time.LocalDateTime;

public record PlayerRoleAdminVO(
        Long id,
        Long accountId,
        String accountName,
        String accountNickname,
        Long serverId,
        String name,
        Integer level,
        Long exp,
        Long gold,
        Long diamond,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt) {
}
