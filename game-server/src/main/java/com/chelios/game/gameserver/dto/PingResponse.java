package com.chelios.game.gameserver.dto;

public record PingResponse(
        String accountId,
        String channel,
        String nickname,
        long serverTime) {
}
