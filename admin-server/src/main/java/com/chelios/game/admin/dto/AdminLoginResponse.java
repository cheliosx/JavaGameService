package com.chelios.game.admin.dto;

import com.chelios.game.admin.security.AdminProfile;

public record AdminLoginResponse(
        String token,
        String tokenType,
        long expiresAt,
        AdminProfile profile) {
}
