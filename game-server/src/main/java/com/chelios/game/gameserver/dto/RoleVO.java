package com.chelios.game.gameserver.dto;

import java.time.LocalDateTime;

/**
 * 角色视图对象，承载角色基础属性、货币、状态与登录时间。
 */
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
