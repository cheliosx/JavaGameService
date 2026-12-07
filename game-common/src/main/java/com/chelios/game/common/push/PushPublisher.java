package com.chelios.game.common.push;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.config.GamePushProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 游戏服/后台 → Redis Stream，推送服消费后下发 WebSocket。
 * 写 Stream 保证消息可重放（推送服重启不丢），Pub/Sub 仅用于低延迟唤醒。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PushPublisher {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final GamePushProperties properties;

    private final AtomicLong writeCount = new AtomicLong();

    public RecordId publish(PushMessage message) {
        try {
            String payload = objectMapper.writeValueAsString(message);
            Map<String, String> fields = new HashMap<>();
            fields.put("payload", payload);
            fields.put("scope", message.scope().name());
            fields.put("type", message.type().name());
            fields.put("userId", message.userId() == null ? "" : message.userId().toString());

            RecordId recordId = redisTemplate.opsForStream()
                    .add(StreamRecords.mapBacked(fields)
                            .withStreamKey(Objects.requireNonNull(properties.getStreamKey())));
            RecordId persistedId = Objects.requireNonNull(recordId);
            redisTemplate.convertAndSend(Objects.requireNonNull(properties.getNotifyChannel()),
                    persistedId.getValue());

            if (writeCount.incrementAndGet() % 200 == 0) {
                try {
                    redisTemplate.opsForStream().trim(Objects.requireNonNull(properties.getStreamKey()),
                            properties.getStreamMaxLen(), true);
                } catch (Exception e) {
                    log.debug("Stream 裁剪失败（非致命）: {}", e.getMessage());
                }
            }
            return persistedId;
        } catch (Exception e) {
            log.error("推送写入 Redis 失败, scope={}, userId={}", message.scope(), message.userId(), e);
            throw new BizException(ErrorCode.PUSH_ERROR);
        }
    }

    public RecordId publishGlobal(PushType type, Long roleId, Long serverId,
                                  String title, String content, Map<String, Object> data) {
        return publish(PushMessage.global(type, roleId, serverId, title, content, data));
    }

    public RecordId publishPrivate(long userId, PushType type, Long roleId, Long serverId,
                                   String title, String content, Map<String, Object> data) {
        return publish(PushMessage.privateTo(userId, type, roleId, serverId, title, content, data));
    }
}
