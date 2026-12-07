package com.chelios.game.admin.security;

import java.util.List;
import java.util.Set;

/**
 * 后台登录身份与权限快照。
 */
public record AdminProfile(
        long id,
        String username,
        String realName,
        List<String> roleCodes,
        List<String> roleNames,
        Set<String> permissions) {

    public boolean hasPermission(String permission) {
        return permissions.contains(permission) || permissions.contains("*");
    }
}
