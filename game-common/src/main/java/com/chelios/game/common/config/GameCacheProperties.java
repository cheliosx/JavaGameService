package com.chelios.game.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Caffeine 本地缓存配置。size 为最大条目数（LRU 淘汰），默认用户/角色缓存 7 天。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "game.cache")
public class GameCacheProperties {

    private CacheSpec user = new CacheSpec(100_000, Duration.ofDays(7));
    private CacheSpec role = new CacheSpec(200_000, Duration.ofDays(7));
    private CacheSpec common = new CacheSpec(10_000, Duration.ofMinutes(10));
    private boolean recordStats = true;

    @Getter
    @Setter
    public static class CacheSpec {

        private long maximumSize;
        private Duration expireAfterWrite;

        public CacheSpec() {
        }

        public CacheSpec(long maximumSize, Duration expireAfterWrite) {
            this.maximumSize = maximumSize;
            this.expireAfterWrite = expireAfterWrite;
        }
    }
}
