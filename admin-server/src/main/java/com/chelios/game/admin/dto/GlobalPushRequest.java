package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GlobalPushRequest(
        String type,
        @NotBlank(message = "标题不能为空")
        @Size(max = 128, message = "标题最长 128 字") String title,
        @NotBlank(message = "内容不能为空") String content) {
}
