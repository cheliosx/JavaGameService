package com.chelios.game.gameserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 世界频道发言请求参数，包含角色 ID 与消息内容。
 */
public record WorldChatRequest(
        @NotBlank(message = "消息不能为空")
        @Size(max = 200, message = "消息最长 200 字")
        String content,
        @NotNull(message = "请指定发言角色") Long roleId) {
}
