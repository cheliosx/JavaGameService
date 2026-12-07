package com.chelios.game.gameserver.service;

import com.chelios.game.common.cache.CacheEvictListener;
import com.chelios.game.common.cache.CacheFactory;
import com.chelios.game.common.config.GameCacheProperties;
import com.chelios.game.common.entity.PlayerRole;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 角色缓存（Caffeine，默认 7 天）。后台改角色、游戏内建号/登录都会失效对应条目。
 */
@Component
@RequiredArgsConstructor
public class RoleCache implements CacheEvictListener {

    private final CacheFactory cacheFactory;
    private final GameCacheProperties properties;

    private Cache<Long, PlayerRole> byId;
    private Cache<String, List<PlayerRole>> byAccountServer;

    @PostConstruct
    void init() {
        this.byId = cacheFactory.build(properties.getRole());
        this.byAccountServer = cacheFactory.build(properties.getRole());
    }

    public PlayerRole get(long roleId) {
        return byId.getIfPresent(roleId);
    }

    public void put(PlayerRole role) {
        if (role != null && role.getId() != null) {
            byId.put(role.getId(), role);
        }
    }

    public List<PlayerRole> getList(long accountId, Long serverId) {
        return byAccountServer.getIfPresent(listKey(accountId, serverId));
    }

    public void putList(long accountId, Long serverId, List<PlayerRole> roles) {
        byAccountServer.put(listKey(accountId, serverId),
                roles == null ? List.of() : List.copyOf(roles));
    }

    public void evictRole(long roleId) {
        byId.invalidate(roleId);
        // 列表里可能包含该角色，列表量小，直接整体失效
        byAccountServer.invalidateAll();
    }

    public void evictAccount(long accountId) {
        byAccountServer.invalidateAll();
    }

    @Override
    public void onRoleEvicted(long roleId) {
        evictRole(roleId);
    }

    @Override
    public void onAccountEvicted(long accountId) {
        evictAccount(accountId);
    }

    private String listKey(long accountId, Long serverId) {
        return accountId + ":" + (serverId == null ? "all" : serverId);
    }
}
