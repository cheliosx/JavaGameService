package com.chelios.game.common.security;

import com.chelios.game.common.cache.CacheFactory;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.config.GameAuthProperties;
import com.chelios.game.common.config.GameCacheProperties;
import com.chelios.game.common.redis.RedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 登录态存取：Redis 为准，本地 Caffeine 承担高频校验（容量与 7 天过期均可配置）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccessTokenStore {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final GameAuthProperties authProperties;
    private final GameCacheProperties cacheProperties;
    private final CacheFactory cacheFactory;

    private Cache<String, AccessToken> localCache;

    @PostConstruct
    void init() {
        this.localCache = cacheFactory.build(
                cacheProperties.getUser().getMaximumSize(),
                authProperties.getLocalCacheTtl());
    }

    public AccessToken issue(long accountId, Channel channel, String nickname) {
        long now = System.currentTimeMillis();
        AccessToken token = new AccessToken(
                HmacSigner.randomAccessId(),
                accountId,
                channel.getCode(),
                nickname,
                HmacSigner.randomSecret(),
                now,
                now + authProperties.getTokenTtl().toMillis());
        try {
            redisTemplate.opsForValue().set(
                    RedisKeys.authToken(token.accessId()),
                    Objects.requireNonNull(objectMapper.writeValueAsString(token)),
                    authProperties.getTokenTtl().toMillis(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            throw new IllegalStateException("保存登录态失败", e);
        }
        localCache.put(token.accessId(), token);
        return token;
    }

    public Optional<AccessToken> get(String accessId) {
        if (accessId == null || accessId.isBlank()) {
            return Optional.empty();
        }
        AccessToken cached = localCache.getIfPresent(accessId);
        if (cached != null && !cached.expired(System.currentTimeMillis())) {
            return Optional.of(cached);
        }
        if (cached != null) {
            localCache.invalidate(accessId);
        }
        String json = redisTemplate.opsForValue().get(RedisKeys.authToken(accessId));
        if (json == null) {
            return Optional.empty();
        }
        try {
            AccessToken token = objectMapper.readValue(json, AccessToken.class);
            if (token.expired(System.currentTimeMillis())) {
                revoke(accessId);
                return Optional.empty();
            }
            localCache.put(accessId, token);
            return Optional.of(token);
        } catch (Exception e) {
            log.warn("登录态反序列化失败, accessId={}", accessId, e);
            revoke(accessId);
            return Optional.empty();
        }
    }

    public void revoke(String accessId) {
        if (accessId == null || accessId.isBlank()) {
            return;
        }
        localCache.invalidate(accessId);
        redisTemplate.delete(RedisKeys.authToken(accessId));
    }
}
