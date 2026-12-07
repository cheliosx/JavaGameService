package com.chelios.game.pushserver.netty;

import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.pushserver.service.PushDispatcher;
import com.chelios.game.pushserver.service.PushTokenService;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Netty WebSocket 服务生命周期管理。与 Spring Boot 的 HTTP 端口分离，避免端口冲突。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NettyPushServer implements SmartLifecycle {

    private final GamePushProperties properties;
    private final PushTokenService tokenService;
    private final PushDispatcher dispatcher;
    private final ConnectionRegistry registry;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel serverChannel;
    private volatile boolean running;

    @Override
    public void start() {
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childHandler(new PushChannelInitializer(properties, tokenService, dispatcher, registry));
            serverChannel = bootstrap.bind(properties.getWsPort()).sync().channel();
            running = true;
            log.info("Netty WebSocket 服务启动成功, port={}, path={}",
                    properties.getWsPort(), properties.getWsPath());
        } catch (Exception e) {
            shutdownGroups();
            throw new IllegalStateException("Netty WebSocket 服务启动失败", e);
        }
    }

    @Override
    public void stop() {
        running = false;
        registry.closeAll();
        if (serverChannel != null) {
            serverChannel.close();
        }
        shutdownGroups();
        log.info("Netty WebSocket 服务已停止");
    }

    @Override
    public void stop(@NonNull Runnable callback) {
        stop();
        callback.run();
    }

    @PreDestroy
    void preDestroy() {
        if (running) {
            stop();
        }
    }

    private void shutdownGroups() {
        if (workerGroup != null) {
            workerGroup.shutdownGracefully(0, 5, TimeUnit.SECONDS);
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully(0, 5, TimeUnit.SECONDS);
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }
}
