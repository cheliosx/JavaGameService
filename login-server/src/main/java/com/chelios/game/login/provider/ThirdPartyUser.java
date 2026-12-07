package com.chelios.game.login.provider;

/**
 * 第三方登录校验结果。
 */
public record ThirdPartyUser(
        String openId,
        String unionId,
        String nickname,
        String avatar) {
}
