package com.chelios.game.pushserver.config;

import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.pushserver.service.StreamConsumer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.lang.NonNull;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pub/Sub 只做唤醒：游戏服写 Stream 后发通知，推送服收到后立刻拉取；
 * 即使通知丢失，StreamConsumer 的定时任务仍会兜底。
 */
@Configuration
public class PushRedisConfig {

    @Bean(name = "pushPollExecutor", destroyMethod = "shutdown")
    public ExecutorService pushPollExecutor() {
        return Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "push-stream-poll");
            thread.setDaemon(true);
            return thread;
        });
    }

    @Bean
    public RedisMessageListenerContainer pushNotifyContainer(@NonNull RedisConnectionFactory connectionFactory,
                                                             GamePushProperties properties,
                                                             StreamConsumer consumer,
                                                             ExecutorService pushPollExecutor) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setBeanName("pushNotifyContainer");
        container.addMessageListener((message, pattern) ->
                        pushPollExecutor.execute(consumer::pollOnce),
                new ChannelTopic(Objects.requireNonNull(properties.getNotifyChannel())));
        return container;
    }
}
