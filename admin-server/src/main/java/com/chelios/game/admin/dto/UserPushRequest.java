package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 定向推送请求参数，包含目标账号、推送类型、标题与内容。
 */
public record UserPushRequest(
        @NotNull(message = "账号ID不能为空") Long accountId,
        String type,
        @NotBlank(message = "标题不能为空")
        @Size(max = 128, message = "标题最长 128 字") String title,
        @NotBlank(message = "内容不能为空") String content) {
}
