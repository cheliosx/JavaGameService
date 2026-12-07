package com.chelios.game.pushserver.service;

import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.common.push.PushMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Redis Stream 消费：Pub/Sub 唤醒即时消费，定时任务兜底，保证消息不因推送服重启而丢失。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StreamConsumer {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final GamePushProperties properties;
    private final PushDispatcher dispatcher;

    private final ReentrantLock pollLock = new ReentrantLock();
    private String consumerName;

    @PostConstruct
    void init() {
        this.consumerName = resolveConsumerName();
        ensureGroup();
        log.info("推送 Stream 消费者初始化完成, stream={}, group={}, consumer={}",
                properties.getStreamKey(), properties.getConsumerGroup(), consumerName);
    }

    /**
     * 兜底扫描：即使 Pub/Sub 通知丢失，也能在数秒内消费到新消息。
     */
    @Scheduled(fixedDelayString = "${game.push.poll-interval-ms:3000}", initialDelayString = "3000")
    public void scheduledPoll() {
        pollOnce();
    }

    @SuppressWarnings("unchecked")
    public void pollOnce() {
        if (!pollLock.tryLock()) {
            return;
        }
        try {
            String streamKey = Objects.requireNonNull(properties.getStreamKey());
            String group = Objects.requireNonNull(properties.getConsumerGroup());
            String consumer = Objects.requireNonNull(consumerName);
            StreamOperations<String, String, String> operations = redisTemplate.opsForStream();
            List<MapRecord<String, String, String>> records = operations.read(
                    Consumer.from(group, consumer),
                    StreamReadOptions.empty().count(50)
                            .block(Objects.requireNonNull(Duration.ofMillis(300))),
                    StreamOffset.create(streamKey, ReadOffset.lastConsumed()));
            if (records == null || records.isEmpty()) {
                return;
            }
            for (MapRecord<String, String, String> record : records) {
                handle(record);
                try {
                    operations.acknowledge(streamKey, group, record.getId());
                } catch (Exception e) {
                    log.warn("推送消息 ACK 失败, id={}", record.getId(), e);
                }
            }
        } catch (Exception e) {
            log.warn("消费推送消息失败: {}", e.getMessage());
        } finally {
            pollLock.unlock();
        }
    }

    private void handle(MapRecord<String, String, String> record) {
        String payload = record.getValue().get("payload");
        if (payload == null) {
            log.warn("推送消息缺少 payload, id={}", record.getId());
            return;
        }
        try {
            PushMessage message = objectMapper.readValue(payload, PushMessage.class);
            dispatcher.dispatch(message);
        } catch (Exception e) {
            log.warn("推送消息处理失败, id={}, payload={}", record.getId(), payload, e);
        }
    }

    private void ensureGroup() {
        byte[] key = Objects.requireNonNull(properties.getStreamKey())
                .getBytes(StandardCharsets.UTF_8);
        String group = Objects.requireNonNull(properties.getConsumerGroup());
        try {
            redisTemplate.execute((RedisCallback<Void>) connection -> {
                connection.streamCommands().xGroupCreate(Objects.requireNonNull(key), group,
                        ReadOffset.from("0"), true);
                return null;
            });
            log.info("已创建推送消费组: {}", group);
        } catch (Exception e) {
            String message = e.getMessage() == null ? "" : e.getMessage();
            if (message.contains("BUSYGROUP")) {
                return;
            }
            // 兼容部分客户端在 Stream 不存在时创建失败的情况
            log.warn("创建推送消费组失败（若已存在可忽略）: {}", message);
        }
    }

    private String resolveConsumerName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName()
                    + "-" + ProcessHandle.current().pid();
        } catch (Exception e) {
            return "push-" + ProcessHandle.current().pid();
        }
    }
}
