package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MailSendRequest(
        @NotNull(message = "账号ID不能为空") Long accountId,
        Long serverId,
        @NotBlank(message = "标题不能为空")
        @Size(max = 128, message = "标题最长 128 字") String title,
        @NotBlank(message = "内容不能为空") String content,
        String mailType) {
}
