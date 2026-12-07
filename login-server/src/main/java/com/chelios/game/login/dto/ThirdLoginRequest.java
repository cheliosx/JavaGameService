package com.chelios.game.login.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 第三方登录请求。code 为平台一次性凭证。
 */
public record ThirdLoginRequest(
        @NotBlank(message = "登录凭证不能为空") String code,
        String anonymousCode,
        String nickname,
        String avatar) {
}
