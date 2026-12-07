package com.chelios.game.common.push;

import java.util.Map;

/**
 * 统一推送负载。userId 为账号 ID（一个账号可能同时有多个角色在线，按账号维度投递）。
 */
public record PushMessage(
        PushType type,
        PushScope scope,
        Long userId,
        Long roleId,
        Long serverId,
        String title,
        String content,
        Map<String, Object> data,
        long createdAt) {

    public static PushMessage global(PushType type, Long roleId, Long serverId,
                                     String title, String content, Map<String, Object> data) {
        return new PushMessage(type, PushScope.GLOBAL, null, roleId, serverId, title, content, data,
                System.currentTimeMillis());
    }

    public static PushMessage privateTo(long userId, PushType type, Long roleId, Long serverId,
                                        String title, String content, Map<String, Object> data) {
        return new PushMessage(type, PushScope.PRIVATE, userId, roleId, serverId, title, content, data,
                System.currentTimeMillis());
    }
}
