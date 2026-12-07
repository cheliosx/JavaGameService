package com.chelios.game.admin.dto;

import java.time.LocalDateTime;

/**
 * 后台角色视图对象，聚合角色属性与所属账号信息。
 */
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
