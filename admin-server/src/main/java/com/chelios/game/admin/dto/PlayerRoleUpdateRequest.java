package com.chelios.game.admin.dto;

public record PlayerRoleUpdateRequest(
        Integer level,
        Long exp,
        Long gold,
        Long diamond,
        Integer status) {
}
