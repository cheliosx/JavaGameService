package com.chelios.game.login.provider;

/**
 * 第三方登录入参。code 为各平台的一次性登录凭证，nickname/avatar 为客户端可选上报的资料。
 */
public record ThirdPartyLoginRequest(
        String code,
        String anonymousCode,
        String nickname,
        String avatar) {
}
