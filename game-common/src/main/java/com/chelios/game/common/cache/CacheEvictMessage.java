package com.chelios.game.common.cache;

/**
 * 跨服务缓存失效消息。
 */
public record CacheEvictMessage(String type, long id) {

    public static final String TYPE_ACCOUNT = "account";
    public static final String TYPE_ROLE = "role";
}
