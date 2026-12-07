package com.chelios.game.pushserver.netty;

import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.pushserver.service.PushDispatcher;
import com.chelios.game.pushserver.service.PushTokenService;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.timeout.IdleStateHandler;

/**
 * WebSocket 通道初始化：HTTP 编解码 → 握手 → 空闲检测 → 业务处理。
 */
public class PushChannelInitializer extends ChannelInitializer<SocketChannel> {

    private static final int MAX_FRAME_SIZE = 64 * 1024;

    private final GamePushProperties properties;
    private final PushTokenService tokenService;
    private final PushDispatcher dispatcher;
    private final ConnectionRegistry registry;

    public PushChannelInitializer(GamePushProperties properties, PushTokenService tokenService,
                                  PushDispatcher dispatcher, ConnectionRegistry registry) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.dispatcher = dispatcher;
        this.registry = registry;
    }

    @Override
    protected void initChannel(SocketChannel ch) {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(new HttpServerCodec());
        pipeline.addLast(new HttpObjectAggregator(MAX_FRAME_SIZE));
        pipeline.addLast(new WebSocketServerProtocolHandler(
                properties.getWsPath(), null, true, MAX_FRAME_SIZE, false, true));
        pipeline.addLast(new IdleStateHandler(properties.getHeartbeatSeconds(), 0, 0));
        pipeline.addLast(new PushFrameHandler(tokenService, dispatcher, registry));
    }
}
