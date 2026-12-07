package com.chelios.game.pushserver.service;

import com.chelios.game.common.push.PushMessage;
import com.chelios.game.common.push.PushScope;
import com.chelios.game.common.push.PushType;
import com.chelios.game.pushserver.netty.ConnectionRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 推送投递单元测试，覆盖全局广播、私聊在线/离线、非法目标与离线补发。
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class PushDispatcherTest {

    @Mock
    private ConnectionRegistry registry;

    @Mock
    private OfflineMessageStore offlineStore;

    private PushDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        dispatcher = new PushDispatcher(registry, offlineStore, new ObjectMapper());
    }

    @Test
    void globalMessageShouldBroadcastAndNeverPersist() {
        PushMessage message = PushMessage.global(PushType.ANNOUNCEMENT, 1L, 1L, "公告", "内容", Map.of());
        when(registry.broadcast(anyString())).thenReturn(2);

        dispatcher.dispatch(message);

        verify(registry).broadcast(anyString());
        verify(registry, never()).sendToUser(eq(9L), anyString());
        verifyNoInteractions(offlineStore);
    }

    @Test
    void privateMessageShouldDeliverWhenOnline() {
        PushMessage message = PushMessage.privateTo(9L, PushType.MAIL, 2L, 1L, "邮件", "内容", Map.of());
        when(registry.sendToUser(eq(9L), anyString())).thenReturn(1);

        dispatcher.dispatch(message);

        verify(registry).sendToUser(eq(9L), anyString());
        verifyNoInteractions(offlineStore);
    }

    @Test
    void privateMessageShouldPersistWhenOffline() {
        PushMessage message = PushMessage.privateTo(9L, PushType.MAIL, 2L, 1L, "邮件", "内容", Map.of());
        when(registry.sendToUser(eq(9L), anyString())).thenReturn(0);

        dispatcher.dispatch(message);

        verify(offlineStore).save(eq(9L), anyString());
    }

    @Test
    void privateMessageWithoutUserIdShouldBeIgnored() {
        PushMessage message = new PushMessage(PushType.SYSTEM, PushScope.PRIVATE, null,
                1L, 1L, "标题", "内容", Map.of(), System.currentTimeMillis());

        dispatcher.dispatch(message);

        verifyNoInteractions(registry, offlineStore);
    }

    @Test
    void flushOfflineShouldWriteAllCachedFrames() {
        Channel channel = mock(Channel.class);
        when(offlineStore.drain(9L)).thenReturn(List.of("one", "two"));
        when(channel.isActive()).thenReturn(true);
        when(channel.isWritable()).thenReturn(true);

        dispatcher.flushOffline(9L, channel);

        verify(channel, times(2)).writeAndFlush(org.mockito.ArgumentMatchers.any(TextWebSocketFrame.class));
    }

    @Test
    void emptyOfflineQueueShouldSkipWrite() {
        Channel channel = mock(Channel.class);
        when(offlineStore.drain(9L)).thenReturn(List.of());

        assertDoesNotThrow(() -> dispatcher.flushOffline(9L, channel));
        verifyNoInteractions(channel);
    }
}
