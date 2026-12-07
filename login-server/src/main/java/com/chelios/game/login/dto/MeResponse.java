package com.chelios.game.login.dto;

public record MeResponse(
        String accountId,
        String accessId,
        String channel,
        String nickname,
        String avatar,
        long expiresAt) {
}
