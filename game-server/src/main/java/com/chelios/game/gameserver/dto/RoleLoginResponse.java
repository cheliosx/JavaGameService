package com.chelios.game.gameserver.dto;

public record RoleLoginResponse(
        RoleVO role,
        String pushToken,
        String pushUrl,
        long pushExpiresAt,
        long unreadMailCount) {
}
