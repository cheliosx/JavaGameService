package com.chelios.game.common.security;

/**
 * 登录服签发的访问凭证。secret 只在登录/刷新响应中返回一次，之后客户端用其签名请求。
 */
public record AccessToken(
        String accessId,
        long accountId,
        String channel,
        String nickname,
        String secret,
        long issuedAt,
        long expiresAt) {

    public boolean expired(long now) {
        return now >= expiresAt;
    }
}
