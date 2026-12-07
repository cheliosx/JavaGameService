package com.chelios.game.login.dto;

/**
 * 当前登录态响应对象，返回账号标识、渠道、昵称与登录态过期时间。
 */
public record MeResponse(
        String accountId,
        String accessId,
        String channel,
        String nickname,
        String avatar,
        long expiresAt) {
}
