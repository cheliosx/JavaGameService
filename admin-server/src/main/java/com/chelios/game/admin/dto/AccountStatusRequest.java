package com.chelios.game.admin.dto;

import jakarta.validation.constraints.NotNull;

public record AccountStatusRequest(
        @NotNull(message = "状态不能为空") Integer status) {
}
