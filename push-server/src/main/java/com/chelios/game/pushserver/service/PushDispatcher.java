package com.chelios.game.pushserver.service;

import com.chelios.game.common.push.PushMessage;
import com.chelios.game.common.push.PushScope;
import com.chelios.game.pushserver.netty.ConnectionRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 推送投递：
 * <ul>
 *   <li>GLOBAL：广播给当前所有在线连接，不保存离线；</li>
 *   <li>PRIVATE：在线即投递；不在线则存入 Redis，玩家上线连接后补发。</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PushDispatcher {

    private final ConnectionRegistry registry;
    private final OfflineMessageStore offlineStore;
    private final ObjectMapper objectMapper;

    public void dispatch(PushMessage message) {
        String frame;
        try {
            frame = Objects.requireNonNull(
                    objectMapper.writeValueAsString(Map.of("cmd", "push", "data", message)));
        } catch (Exception e) {
            log.warn("推送消息序列化失败: {}", message, e);
            return;
        }

        if (message.scope() == PushScope.GLOBAL) {
            int sent = registry.broadcast(frame);
            log.debug("全局推送 type={}, 在线送达={}", message.type(), sent);
            return;
        }

        Long userId = message.userId();
        if (userId == null) {
            log.warn("私聊推送缺少 userId, type={}", message.type());
            return;
        }
        int sent = registry.sendToUser(userId, frame);
        if (sent == 0) {
            offlineStore.save(userId, frame);
            log.debug("玩家不在线，已暂存离线消息, userId={}, type={}", userId, message.type());
        }
    }

    /**
     * 连接建立后补发离线消息。
     */
    public void flushOffline(long userId, Channel channel) {
        List<String> messages = offlineStore.drain(userId);
        if (messages.isEmpty()) {
            return;
        }
        for (String message : messages) {
            if (channel.isActive() && channel.isWritable()) {
                channel.writeAndFlush(new TextWebSocketFrame(message));
            }
        }
        log.info("补发离线消息完成, accountId={}, count={}", userId, messages.size());
    }
}
