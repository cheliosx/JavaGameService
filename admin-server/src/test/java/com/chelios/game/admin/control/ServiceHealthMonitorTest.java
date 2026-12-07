package com.chelios.game.admin.control;

import com.chelios.game.admin.config.AdminControlProperties;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 服务健康监控单元测试，覆盖故障阈值告警与恢复通知。
 */
@ExtendWith(MockitoExtension.class)
class ServiceHealthMonitorTest {

    @Mock
    private AlertMailService alertMailService;

    private HttpServer httpServer;
    private final AtomicInteger statusCode = new AtomicInteger(500);
    private ServiceHealthMonitor monitor;

    @BeforeEach
    void setUp() throws Exception {
        httpServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        httpServer.createContext("/health", exchange -> {
            exchange.sendResponseHeaders(statusCode.get(), -1);
            exchange.close();
        });
        httpServer.start();

        AdminControlProperties properties = new AdminControlProperties();
        properties.getMonitor().setFailureThreshold(1);
        properties.getMonitor().setTimeoutMs(1000);
        properties.getLogin().setHealthUrl("http://127.0.0.1:" + httpServer.getAddress().getPort() + "/health");
        properties.getGame().setHealthUrl(null);
        properties.getPush().setHealthUrl(null);
        monitor = new ServiceHealthMonitor(properties, alertMailService);
        monitor.init();
        when(alertMailService.send(anyString(), anyString())).thenReturn(true);
    }

    @AfterEach
    void tearDown() {
        httpServer.stop(0);
    }

    @Test
    void failureShouldAlertAndRecoveryShouldNotify() {
        monitor.checkAll();

        assertFalse(monitor.isHealthy("login"));
        verify(alertMailService).send(contains("不可用"), anyString());

        clearInvocations(alertMailService);
        statusCode.set(200);
        monitor.checkAll();

        assertTrue(monitor.isHealthy("login"));
        verify(alertMailService).send(contains("已恢复"), anyString());
    }
}
