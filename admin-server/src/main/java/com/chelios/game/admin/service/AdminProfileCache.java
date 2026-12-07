package com.chelios.game.admin.service;

import com.chelios.game.admin.security.AdminProfile;
import com.chelios.game.common.cache.CacheFactory;
import com.chelios.game.common.config.GameCacheProperties;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 管理员权限快照缓存，默认 10 分钟；角色/权限变更时主动清理。
 */
@Component
@RequiredArgsConstructor
public class AdminProfileCache {

    private final CacheFactory cacheFactory;
    private final GameCacheProperties properties;

    private Cache<Long, AdminProfile> cache;

    @PostConstruct
    void init() {
        this.cache = cacheFactory.build(properties.getCommon());
    }

    public AdminProfile get(long userId) {
        return cache.getIfPresent(userId);
    }

    public void put(AdminProfile profile) {
        cache.put(profile.id(), profile);
    }

    public void invalidate(long userId) {
        cache.invalidate(userId);
    }

    public void invalidateAll() {
        cache.invalidateAll();
    }
}
