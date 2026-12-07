package com.chelios.game.admin.security;

import java.util.List;
import java.util.Set;

/**
 * 后台管理员登录身份与权限快照，供鉴权拦截器、权限切面与前端菜单使用。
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
