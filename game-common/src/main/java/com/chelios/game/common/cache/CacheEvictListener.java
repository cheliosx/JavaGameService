package com.chelios.game.common.cache;

/**
 * 由登录服/游戏服实现，用于在收到广播后清理本地缓存。
 */
public interface CacheEvictListener {

    default void onAccountEvicted(long accountId) {
    }

    default void onRoleEvicted(long roleId) {
    }
}
