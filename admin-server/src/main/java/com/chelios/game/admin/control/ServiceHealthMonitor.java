package com.chelios.game.admin.control;

import com.chelios.game.admin.config.AdminControlProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 服务健康监控：定时探测登录服、游戏服、推送服，状态切换时发送邮件告警。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceHealthMonitor {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AdminControlProperties properties;
    private final AlertMailService alertMailService;

    private final Map<String, MutableState> states = new ConcurrentHashMap<>();
    private volatile HttpClient httpClient;

    @PostConstruct
    void init() {
        states.put("login", new MutableState(properties.getLogin().getTitle()));
        states.put("game", new MutableState(properties.getGame().getTitle()));
        states.put("push", new MutableState(properties.getPush().getTitle()));
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.getMonitor().getTimeoutMs()))
                .build();
    }

    @Scheduled(fixedDelayString = "${game.admin.control.monitor.interval-ms:15000}",
            initialDelayString = "${game.admin.control.monitor.initial-delay-ms:5000}")
    public void checkAll() {
        check("login", properties.getLogin());
        check("game", properties.getGame());
        check("push", properties.getPush());
    }

    public boolean isHealthy(String name) {
        MutableState state = states.get(name);
        return state != null && state.healthy;
    }

    public boolean checkNow(String name) {
        switch (name) {
            case "login" -> check("login", properties.getLogin());
            case "game" -> check("game", properties.getGame());
            case "push" -> check("push", properties.getPush());
            default -> {
                return false;
            }
        }
        return isHealthy(name);
    }

    public ServiceStatusVO status(String name, boolean managed, Long pid) {
        MutableState state = states.get(name);
        if (state == null) {
            return null;
        }
        synchronized (state) {
            return new ServiceStatusVO(name, state.title, state.healthy, state.checked,
                    managed, pid, state.latencyMs, state.checkedAt, state.failures, state.message);
        }
    }

    public Map<String, ServiceStatusVO> statuses() {
        Map<String, ServiceStatusVO> result = new LinkedHashMap<>();
        for (String name : states.keySet()) {
            result.put(name, status(name, false, null));
        }
        return result;
    }

    public boolean sendTestEmail() {
        return alertMailService.sendTest();
    }

    private void check(String name, AdminControlProperties.Service service) {
        MutableState state = states.get(name);
        if (state == null || service == null || service.getHealthUrl() == null) {
            return;
        }
        long started = System.currentTimeMillis();
        boolean healthy;
        String message;
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(service.getHealthUrl()))
                    .timeout(Duration.ofMillis(properties.getMonitor().getTimeoutMs()))
                    .GET()
                    .build();
            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            healthy = response.statusCode() >= 200 && response.statusCode() < 300;
            message = healthy ? "OK" : "HTTP " + response.statusCode();
        } catch (Exception e) {
            healthy = false;
            message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        }
        long latency = System.currentTimeMillis() - started;
        boolean alert = false;
        boolean recovered = false;
        synchronized (state) {
            state.checked = true;
            state.checkedAt = System.currentTimeMillis();
            state.latencyMs = latency;
            state.message = message;
            if (healthy) {
                state.failures = 0;
                if (state.alerted) {
                    state.alerted = false;
                    recovered = true;
                }
            } else {
                state.failures++;
                if (!state.alerted && state.failures >= properties.getMonitor().getFailureThreshold()) {
                    state.alerted = true;
                    alert = true;
                }
            }
            state.healthy = healthy;
        }
        if (alert) {
            sendAlert(name, state.title, "服务不可用", service.getHealthUrl(), message);
        }
        if (recovered) {
            sendAlert(name, state.title, "服务已恢复", service.getHealthUrl(), "OK");
        }
    }

    private void sendAlert(String name, String title, String status, String url, String detail) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        String subject = "[Chelios Game] " + title + " " + status;
        String body = "服务：" + title + " (" + name + ")\n"
                + "状态：" + status + "\n"
                + "时间：" + timestamp + "\n"
                + "健康检查：" + url + "\n"
                + "详情：" + detail + "\n"
                + "后台地址：http://127.0.0.1:8084";
        if (alertMailService.send(subject, body)) {
            log.info("已发送服务告警邮件: {} {}", title, status);
        } else {
            log.warn("服务状态异常但告警邮件未发送（未启用或 SMTP 失败）: {} {}", title, status);
        }
    }

    private static final class MutableState {
        private final String title;
        private volatile boolean healthy;
        private volatile boolean checked;
        private volatile boolean alerted;
        private volatile int failures;
        private volatile long latencyMs;
        private volatile long checkedAt;
        private volatile String message = "等待首次检查";

        private MutableState(String title) {
            this.title = title;
        }
    }
}
