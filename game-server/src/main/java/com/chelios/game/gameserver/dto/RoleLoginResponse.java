package com.chelios.game.gameserver.dto;

/**
 * 角色登录响应对象，返回角色信息、推送令牌、推送地址与未读邮件数。
 */
public record RoleLoginResponse(
        RoleVO role,
        String pushToken,
        String pushUrl,
        long pushExpiresAt,
        long unreadMailCount) {
}
