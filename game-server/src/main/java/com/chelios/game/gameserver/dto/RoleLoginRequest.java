package com.chelios.game.gameserver.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 角色进入游戏请求参数，指定要登录的角色 ID。
 */
public record RoleLoginRequest(@NotNull(message = "角色ID不能为空") Long roleId) {
}
