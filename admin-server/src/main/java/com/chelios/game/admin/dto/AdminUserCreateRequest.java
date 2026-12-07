package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 新建管理员请求参数，包含用户名、初始密码、姓名与角色集合。
 */
public record AdminUserCreateRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 4, max = 32, message = "用户名长度需为 4-32 位") String username,
        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 32, message = "密码长度需为 8-32 位") String password,
        @Size(max = 64, message = "姓名最长 64 字") String realName,
        @NotEmpty(message = "至少选择一个角色") List<Long> roleIds) {
}
