package com.chelios.game.common.cache;

import com.chelios.game.common.config.GameCacheProperties;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Caffeine 缓存构建器。所有本地缓存都走这里，保证容量、过期时间与统计口径一致。
 */
@Component
@RequiredArgsConstructor
public class CacheFactory {

    private final GameCacheProperties properties;

    public <K, V> com.github.benmanes.caffeine.cache.Cache<K, V> build(GameCacheProperties.CacheSpec spec) {
        return build(spec.getMaximumSize(), spec.getExpireAfterWrite());
    }

    public <K, V> com.github.benmanes.caffeine.cache.Cache<K, V> build(long maximumSize, Duration expireAfterWrite) {
        Caffeine<Object, Object> builder = Caffeine.newBuilder()
                .maximumSize(maximumSize <= 0 ? 1_000 : maximumSize);
        if (expireAfterWrite != null && !expireAfterWrite.isZero() && !expireAfterWrite.isNegative()) {
            builder.expireAfterWrite(expireAfterWrite);
        }
        if (properties.isRecordStats()) {
            builder.recordStats();
        }
        return builder.build();
    }
}
