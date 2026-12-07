package com.chelios.game.login.provider;

/**
 * 第三方登录校验结果，封装平台 openId、unionId 与可选昵称、头像。
 */
public record ThirdPartyUser(
        String openId,
        String unionId,
        String nickname,
        String avatar) {
}
