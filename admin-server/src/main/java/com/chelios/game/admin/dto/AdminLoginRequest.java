package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 后台登录请求参数，包含管理员用户名与密码。
 */
public record AdminLoginRequest(
        @NotBlank(message = "用户名不能为空") String username,
        @NotBlank(message = "密码不能为空") String password) {
}
