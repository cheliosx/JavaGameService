package com.chelios.game.admin.dto;

import com.chelios.game.admin.security.AdminProfile;

/**
 * 后台登录响应对象，返回 JWT、令牌类型、过期时间与权限快照。
 */
public record AdminLoginResponse(
        String token,
        String tokenType,
        long expiresAt,
        AdminProfile profile) {
}
