package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 账号状态变更请求参数，指定目标状态（正常、封禁、禁用）。
 */
public record AccountStatusRequest(
        @NotNull(message = "状态不能为空") Integer status) {
}
