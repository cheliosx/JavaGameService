package com.chelios.game.admin.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 编辑管理员请求参数，支持修改姓名、状态与角色集合。
 */
public record AdminUserUpdateRequest(
        @Size(max = 64, message = "姓名最长 64 字") String realName,
        Integer status,
        List<Long> roleIds) {
}
