package com.chelios.game.login.dto;

/**
 * 登录响应。secret 仅在此返回一次，客户端需要安全保存；之后所有游戏服请求使用 accessId + secret 签名。
 */
public record LoginResponse(
        String accountId,
        String accessId,
        String secret,
        String channel,
        String nickname,
        String avatar,
        long expiresAt,
        boolean newUser) {
}
