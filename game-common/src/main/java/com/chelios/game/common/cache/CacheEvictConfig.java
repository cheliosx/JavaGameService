package com.chelios.game.common.cache;

import com.chelios.game.common.redis.RedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.lang.NonNull;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 订阅缓存失效广播，分发给各服务的 CacheEvictListener。
 */
@Slf4j
@Configuration
public class CacheEvictConfig {

    @Bean
    public RedisMessageListenerContainer cacheEvictContainer(@NonNull RedisConnectionFactory connectionFactory,
                                                             ObjectMapper objectMapper,
                                                             List<CacheEvictListener> listeners) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setBeanName("cacheEvictContainer");
        container.addMessageListener((message, pattern) -> {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            try {
                CacheEvictMessage event = objectMapper.readValue(body, CacheEvictMessage.class);
                for (CacheEvictListener listener : listeners) {
                    if (CacheEvictMessage.TYPE_ACCOUNT.equals(event.type())) {
                        listener.onAccountEvicted(event.id());
                    } else if (CacheEvictMessage.TYPE_ROLE.equals(event.type())) {
                        listener.onRoleEvicted(event.id());
                    }
                }
            } catch (Exception e) {
                log.warn("缓存失效消息处理失败: {}", body, e);
            }
        }, new ChannelTopic(RedisKeys.CACHE_EVICT_CHANNEL));
        return container;
    }
}
