package com.chelios.game.admin.dto;

/**
 * 角色属性调整请求参数，支持等级、经验、金币、钻石与状态修改。
 */
public record PlayerRoleUpdateRequest(
        Integer level,
        Long exp,
        Long gold,
        Long diamond,
        Integer status) {
}
