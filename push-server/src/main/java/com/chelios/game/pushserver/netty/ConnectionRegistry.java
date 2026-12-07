package com.chelios.game.pushserver.netty;

import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 在线连接注册表：账号 ID → 多条连接（同一账号多端 / 多角色）。
 */
@Slf4j
@Component
public class ConnectionRegistry {

    private final Map<Long, Set<Channel>> connections = new ConcurrentHashMap<>();

    public void register(long accountId, Channel channel) {
        connections.computeIfAbsent(accountId, key -> ConcurrentHashMap.newKeySet()).add(channel);
    }

    public void unregister(long accountId, Channel channel) {
        Set<Channel> channels = connections.get(accountId);
        if (channels == null) {
            return;
        }
        channels.remove(channel);
        if (channels.isEmpty()) {
            connections.remove(accountId, channels);
        }
    }

    public boolean isOnline(long accountId) {
        Set<Channel> channels = connections.get(accountId);
        return channels != null && !channels.isEmpty();
    }

    public int onlineUsers() {
        return (int) connections.values().stream().filter(set -> !set.isEmpty()).count();
    }

    /**
     * @return 成功写出的连接数，0 表示账号不在线
     */
    public int sendToUser(long accountId, String text) {
        Set<Channel> channels = connections.get(accountId);
        if (channels == null || channels.isEmpty()) {
            return 0;
        }
        int sent = 0;
        for (Channel channel : channels) {
            if (write(channel, text)) {
                sent++;
            }
        }
        return sent;
    }

    public int broadcast(String text) {
        int sent = 0;
        for (Set<Channel> channels : connections.values()) {
            for (Channel channel : channels) {
                if (write(channel, text)) {
                    sent++;
                }
            }
        }
        return sent;
    }

    public void closeAll() {
        for (Set<Channel> channels : connections.values()) {
            for (Channel channel : channels) {
                channel.close();
            }
        }
        connections.clear();
    }

    private boolean write(Channel channel, String text) {
        if (channel == null || !channel.isActive() || !channel.isWritable()) {
            return false;
        }
        channel.writeAndFlush(new TextWebSocketFrame(text));
        return true;
    }
}
