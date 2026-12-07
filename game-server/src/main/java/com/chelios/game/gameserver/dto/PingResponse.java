package com.chelios.game.gameserver.dto;

/**
 * 连通性探测响应，返回账号标识、渠道、昵称与服务器时间。
 */
public record PingResponse(
        String accountId,
        String channel,
        String nickname,
        long serverTime) {
}
