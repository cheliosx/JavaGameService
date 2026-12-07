package com.chelios.game.gameserver.dto;

/**
 * 角色注销请求参数，携带需要失效的推送令牌。
 */
public record LogoutRequest(String pushToken) {
}
