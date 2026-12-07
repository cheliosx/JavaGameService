package com.chelios.game.gameserver.dto;

import java.time.LocalDateTime;

public record RoleVO(
        Long id,
        Long accountId,
        Long serverId,
        String serverName,
        String name,
        Integer level,
        Long exp,
        Long gold,
        Long diamond,
        String avatar,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt) {
}
