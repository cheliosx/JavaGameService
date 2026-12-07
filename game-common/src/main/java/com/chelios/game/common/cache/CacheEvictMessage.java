package com.chelios.game.common.cache;

/**
 * 缓存失效广播消息，携带需要失效的实体类型（账号或角色）与对应 ID。
 */
public record CacheEvictMessage(String type, long id) {

    public static final String TYPE_ACCOUNT = "account";
    public static final String TYPE_ROLE = "role";
}
