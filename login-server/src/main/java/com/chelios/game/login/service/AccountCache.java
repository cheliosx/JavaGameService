package com.chelios.game.login.service;

import com.chelios.game.common.cache.CacheEvictListener;
import com.chelios.game.common.cache.CacheFactory;
import com.chelios.game.common.config.GameCacheProperties;
import com.chelios.game.common.entity.Account;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 登录服账号本地缓存（Caffeine，默认 7 天），容量与过期时间来自 game.cache.user。
 */
@Component
@RequiredArgsConstructor
public class AccountCache implements CacheEvictListener {

    private final CacheFactory cacheFactory;
    private final GameCacheProperties properties;

    private Cache<Long, Account> byId;
    private Cache<String, Account> byExternal;

    @PostConstruct
    void init() {
        this.byId = cacheFactory.build(properties.getUser());
        this.byExternal = cacheFactory.build(properties.getUser());
    }

    public Account getById(long accountId) {
        return byId.getIfPresent(accountId);
    }

    public Account getByExternal(String channel, String externalId) {
        return byExternal.getIfPresent(externalKey(channel, externalId));
    }

    public void put(Account account) {
        if (account == null || account.getId() == null) {
            return;
        }
        byId.put(account.getId(), account);
        if (account.getExternalId() != null) {
            byExternal.put(externalKey(account.getChannel(), account.getExternalId()), account);
        }
    }

    public void evict(long accountId) {
        Account cached = byId.getIfPresent(accountId);
        byId.invalidate(accountId);
        if (cached != null) {
            byExternal.invalidate(externalKey(cached.getChannel(), cached.getExternalId()));
        }
    }

    @Override
    public void onAccountEvicted(long accountId) {
        evict(accountId);
    }

    private String externalKey(String channel, String externalId) {
        return channel + ":" + externalId;
    }
}
