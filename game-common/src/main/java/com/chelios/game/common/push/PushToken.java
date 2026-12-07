package com.chelios.game.common.push;

/**
 * 客户端连接推送服使用的短期令牌，角色登录时签发。
 */
public record PushToken(
        String token,
        long accountId,
        long roleId,
        long serverId,
        String nickname,
        long expiresAt) {

    public boolean expired(long now) {
        return now >= expiresAt;
    }
}
