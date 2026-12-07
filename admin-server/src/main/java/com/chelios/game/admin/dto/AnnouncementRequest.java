package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 公告新建与编辑请求参数，包含标题、内容、类型、渠道范围、生效时间与权重。
 */
public record AnnouncementRequest(
        @NotBlank(message = "标题不能为空")
        @Size(max = 128, message = "标题最长 128 字") String title,
        @NotBlank(message = "内容不能为空") String content,
        Integer type,
        String channelScope,
        Integer status,
        Integer priority,
        LocalDateTime startTime,
        LocalDateTime endTime) {
}
