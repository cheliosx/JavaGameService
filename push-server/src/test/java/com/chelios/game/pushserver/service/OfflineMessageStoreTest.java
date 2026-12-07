package com.chelios.game.pushserver.service;

import com.chelios.game.common.config.GamePushProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 离线消息存储单元测试，覆盖入队、裁剪、过期设置、读取清理与异常容错。
 */
@ExtendWith(MockitoExtension.class)
class OfflineMessageStoreTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ListOperations<String, String> listOperations;

    private OfflineMessageStore store;

    @BeforeEach
    void setUp() {
        store = new OfflineMessageStore(redisTemplate, new GamePushProperties());
    }

    @Test
    void saveShouldPushTrimAndExpire() {
        when(redisTemplate.opsForList()).thenReturn(listOperations);

        store.save(7L, "{\"cmd\":\"push\"}");

        verify(listOperations).rightPush("push:offline:7", "{\"cmd\":\"push\"}");
        verify(listOperations).trim("push:offline:7", -200, -1);
        verify(redisTemplate).expire("push:offline:7",
                GamePushPropertiesDefaults.OFFLINE_TTL_MS, TimeUnit.MILLISECONDS);
    }

    @Test
    void drainShouldReadAndDeleteQueue() {
        when(redisTemplate.opsForList()).thenReturn(listOperations);
        when(listOperations.range("push:offline:7", 0, -1)).thenReturn(List.of("a", "b"));

        assertEquals(List.of("a", "b"), store.drain(7L));
        verify(redisTemplate).delete("push:offline:7");
    }

    @Test
    void drainShouldReturnEmptyWhenQueueMissing() {
        when(redisTemplate.opsForList()).thenReturn(listOperations);
        when(listOperations.range("push:offline:7", 0, -1)).thenReturn(null);

        assertEquals(List.of(), store.drain(7L));
    }

    @Test
    void redisFailureShouldBeSwallowed() {
        when(redisTemplate.opsForList()).thenReturn(listOperations);
        doThrow(new IllegalStateException("redis down"))
                .when(listOperations).rightPush(anyString(), anyString());

        assertDoesNotThrow(() -> store.save(7L, "message"));
    }

    private static final class GamePushPropertiesDefaults {
        private static final long OFFLINE_TTL_MS = 7L * 24 * 60 * 60 * 1000;
    }
}
