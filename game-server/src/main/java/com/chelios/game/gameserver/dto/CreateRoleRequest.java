package com.chelios.game.gameserver.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 创建角色请求参数，包含区服、角色名与头像。
 */
public record CreateRoleRequest(
        @NotNull(message = "请选择区服") Long serverId,
        @Size(min = 2, max = 12, message = "角色名长度需为 2-12 位") String name,
        String avatar) {
}
