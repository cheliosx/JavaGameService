package com.chelios.game.pushserver.netty;

import com.chelios.game.common.push.PushToken;
import com.chelios.game.pushserver.service.PushDispatcher;
import com.chelios.game.pushserver.service.PushTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.websocketx.CloseWebSocketFrame;
import io.netty.handler.codec.http.websocketx.PingWebSocketFrame;
import io.netty.handler.codec.http.websocketx.PongWebSocketFrame;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Optional;

/**
 * 连接鉴权、心跳与消息接收。
 *
 * <p>客户端连接：ws://host:8083/ws?token=角色登录返回的 pushToken</p>
 * <p>下行帧：{"cmd":"connected"| "push" | "pong", ...}</p>
 */
@Slf4j
public class PushFrameHandler extends SimpleChannelInboundHandler<WebSocketFrame> {

    private static final AttributeKey<Long> ACCOUNT_ID = AttributeKey.valueOf("accountId");
    private static final AttributeKey<Long> ROLE_ID = AttributeKey.valueOf("roleId");
    private static final AttributeKey<Long> SERVER_ID = AttributeKey.valueOf("serverId");
    private static final AttributeKey<Boolean> AUTHENTICATED = AttributeKey.valueOf("authenticated");
    private static final AttributeKey<Boolean> PING_SENT = AttributeKey.valueOf("pingSent");

    private final PushTokenService tokenService;
    private final PushDispatcher dispatcher;
    private final ConnectionRegistry registry;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PushFrameHandler(PushTokenService tokenService, PushDispatcher dispatcher,
                            ConnectionRegistry registry) {
        this.tokenService = tokenService;
        this.dispatcher = dispatcher;
        this.registry = registry;
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof WebSocketServerProtocolHandler.HandshakeComplete handshake) {
            authenticate(ctx, handshake.requestUri());
            return;
        }
        if (evt instanceof IdleStateEvent idle && idle.state() == IdleState.READER_IDLE) {
            Channel channel = ctx.channel();
            if (Boolean.TRUE.equals(channel.attr(PING_SENT).get())) {
                log.debug("WebSocket 心跳超时，关闭连接: {}", channel.remoteAddress());
                channel.close();
                return;
            }
            channel.attr(PING_SENT).set(true);
            channel.writeAndFlush(new PingWebSocketFrame());
            return;
        }
        super.userEventTriggered(ctx, evt);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, WebSocketFrame frame) {
        Channel channel = ctx.channel();
        channel.attr(PING_SENT).set(false);

        if (frame instanceof TextWebSocketFrame textFrame) {
            handleText(ctx, textFrame.text());
            return;
        }
        if (frame instanceof PongWebSocketFrame) {
            return;
        }
        if (frame instanceof CloseWebSocketFrame) {
            channel.close();
            return;
        }
        if (frame instanceof PingWebSocketFrame) {
            channel.writeAndFlush(new PongWebSocketFrame(frame.content().retain()));
        }
    }

    private void authenticate(ChannelHandlerContext ctx, String requestUri) {
        Channel channel = ctx.channel();
        String token = new QueryStringDecoder(requestUri).parameters()
                .getOrDefault("token", java.util.List.of())
                .stream().findFirst().orElse(null);

        // 每新建连接一次 Redis 查询，连接建立频率远低于消息推送，可接受同步调用
        Optional<PushToken> verified = tokenService.verify(token);
        if (verified.isEmpty()) {
            log.info("WebSocket 鉴权失败, remote={}", channel.remoteAddress());
            channel.writeAndFlush(new CloseWebSocketFrame(4001, "unauthorized"))
                    .addListener(io.netty.channel.ChannelFutureListener.CLOSE);
            return;
        }

        PushToken pushToken = verified.get();
        channel.attr(ACCOUNT_ID).set(pushToken.accountId());
        channel.attr(ROLE_ID).set(pushToken.roleId());
        channel.attr(SERVER_ID).set(pushToken.serverId());
        channel.attr(AUTHENTICATED).set(true);

        registry.register(pushToken.accountId(), channel);
        send(ctx, Map.of("cmd", "connected", "data", Map.of(
                "accountId", String.valueOf(pushToken.accountId()),
                "roleId", pushToken.roleId(),
                "serverId", pushToken.serverId(),
                "nickname", pushToken.nickname())));
        dispatcher.flushOffline(pushToken.accountId(), channel);
        log.info("WebSocket 已连接, accountId={}, roleId={}, online={}",
                pushToken.accountId(), pushToken.roleId(), registry.onlineUsers());
    }

    private void handleText(ChannelHandlerContext ctx, String text) {
        if (Boolean.TRUE.equals(ctx.channel().attr(AUTHENTICATED).get()) && "ping".equalsIgnoreCase(text.trim())) {
            send(ctx, Map.of("cmd", "pong", "timestamp", System.currentTimeMillis()));
        }
    }

    private void send(ChannelHandlerContext ctx, Object payload) {
        try {
            ctx.channel().writeAndFlush(new TextWebSocketFrame(objectMapper.writeValueAsString(payload)));
        } catch (Exception e) {
            log.warn("WebSocket 响应序列化失败", e);
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        Long accountId = ctx.channel().attr(ACCOUNT_ID).get();
        if (accountId != null) {
            registry.unregister(accountId, ctx.channel());
            log.info("WebSocket 断开, accountId={}, online={}", accountId, registry.onlineUsers());
        }
        super.channelInactive(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.warn("WebSocket 连接异常: {}", cause.getMessage());
        ctx.close();
    }
}
