package com.chelios.game.gameserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 私聊请求参数，包含发送角色、目标角色与消息内容。
 */
public record PrivateChatRequest(
        @NotNull(message = "接收方角色不能为空") Long targetRoleId,
        @NotBlank(message = "消息不能为空")
        @Size(max = 200, message = "消息最长 200 字")
        String content,
        @NotNull(message = "请指定发送角色") Long fromRoleId) {
}
