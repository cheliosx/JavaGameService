package com.chelios.game.pushserver.netty;

import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 在线连接注册表单元测试，覆盖注册、注销、在线统计与按账号/广播写出。
 */
class ConnectionRegistryTest {

    @Test
    void registerAndUnregisterShouldTrackOnlineState() {
        ConnectionRegistry registry = new ConnectionRegistry();
        Channel channel = activeChannel();

        registry.register(7L, channel);
        assertTrue(registry.isOnline(7L));
        assertEquals(1, registry.onlineUsers());

        registry.unregister(7L, channel);
        assertFalse(registry.isOnline(7L));
        assertEquals(0, registry.onlineUsers());
    }

    @Test
    void sendToUserShouldWriteAllActiveConnections() {
        ConnectionRegistry registry = new ConnectionRegistry();
        Channel first = activeChannel();
        Channel second = activeChannel();
        registry.register(7L, first);
        registry.register(7L, second);

        assertEquals(2, registry.sendToUser(7L, "hello"));
        verify(first).writeAndFlush(any(TextWebSocketFrame.class));
        verify(second).writeAndFlush(any(TextWebSocketFrame.class));
    }

    @Test
    void inactiveChannelShouldBeSkipped() {
        ConnectionRegistry registry = new ConnectionRegistry();
        Channel inactive = mock(Channel.class);
        when(inactive.isActive()).thenReturn(false);
        registry.register(7L, inactive);

        assertEquals(0, registry.sendToUser(7L, "hello"));
        assertEquals(0, registry.broadcast("hello"));
    }

    @Test
    void offlineAccountShouldReturnZero() {
        ConnectionRegistry registry = new ConnectionRegistry();
        assertEquals(0, registry.sendToUser(9L, "hello"));
        assertFalse(registry.isOnline(9L));
    }

    private Channel activeChannel() {
        Channel channel = mock(Channel.class);
        when(channel.isActive()).thenReturn(true);
        when(channel.isWritable()).thenReturn(true);
        return channel;
    }
}
