package com.chelios.game.login.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 账号密码登录请求参数，包含用户名与密码。
 */
public record PasswordLoginRequest(
        @NotBlank(message = "用户名不能为空") String username,
        @NotBlank(message = "密码不能为空") String password) {
}
