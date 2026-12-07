package com.chelios.game.common.redis;

/**
 * Redis key 统一收口，避免散落在业务代码中。
 */
public final class RedisKeys {

    public static final String AUTH_TOKEN_PREFIX = "auth:access:";
    public static final String AUTH_NONCE_PREFIX = "auth:nonce:";
    public static final String LOGIN_FAIL_PREFIX = "login:fail:";
    public static final String ADMIN_TOKEN_BLACKLIST_PREFIX = "admin:token:blacklist:";
    public static final String CACHE_EVICT_CHANNEL = "cache:evict";
    public static final String PUSH_ONLINE_COUNT = "push:online:count";
    public static final String CHAT_WORLD_PREFIX = "chat:world:";

    private RedisKeys() {
    }

    public static String authToken(String accessId) {
        return AUTH_TOKEN_PREFIX + accessId;
    }

    public static String authNonce(String accessId, String nonce) {
        return AUTH_NONCE_PREFIX + accessId + ":" + nonce;
    }

    public static String loginFail(String channel, String identifier) {
        return LOGIN_FAIL_PREFIX + channel + ":" + identifier;
    }
}
