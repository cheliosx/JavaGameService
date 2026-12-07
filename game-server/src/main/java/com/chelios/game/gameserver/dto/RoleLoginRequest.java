package com.chelios.game.gameserver.dto;

import jakarta.validation.constraints.NotNull;

public record RoleLoginRequest(@NotNull(message = "角色ID不能为空") Long roleId) {
}
