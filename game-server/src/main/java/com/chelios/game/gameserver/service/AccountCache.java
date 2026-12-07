package com.chelios.game.gameserver.service;

import com.chelios.game.common.cache.CacheEvictListener;
import com.chelios.game.common.cache.CacheFactory;
import com.chelios.game.common.config.GameCacheProperties;
import com.chelios.game.common.entity.Account;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 游戏服账号缓存（Caffeine，默认 7 天）。管理后台封禁后通过 Redis 广播即时失效。
 */
@Component
@RequiredArgsConstructor
public class AccountCache implements CacheEvictListener {

    private final CacheFactory cacheFactory;
    private final GameCacheProperties properties;

    private Cache<Long, Account> byId;

    @PostConstruct
    void init() {
        this.byId = cacheFactory.build(properties.getUser());
    }

    public Account get(long accountId) {
        return byId.getIfPresent(accountId);
    }

    public void put(Account account) {
        if (account != null && account.getId() != null) {
            byId.put(account.getId(), account);
        }
    }

    @Override
    public void onAccountEvicted(long accountId) {
        byId.invalidate(accountId);
    }
}
