package com.chelios.game.admin.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

public record AdminUserUpdateRequest(
        @Size(max = 64, message = "姓名最长 64 字") String realName,
        Integer status,
        List<Long> roleIds) {
}
