package com.chelios.game.admin.control;

import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.common.api.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 服务健康监控接口。服务启停由 deploy-worker / systemd 负责，不再提供本机进程控制。
 */
@RestController
@RequestMapping("/api/admin/monitor")
@RequiredArgsConstructor
public class ServiceMonitorController {

    private final ServiceHealthMonitor healthMonitor;

    @GetMapping("/status")
    @RequirePermission("dashboard:view")
    public ApiResult<List<ServiceStatusVO>> status() {
        return ApiResult.ok(healthMonitor.statuses());
    }

    @PostMapping("/email/test")
    @RequirePermission("server:update")
    @OpLog(module = "服务", action = "测试告警邮件")
    public ApiResult<Map<String, Object>> testEmail() {
        boolean sent = healthMonitor.sendTestEmail();
        return ApiResult.ok(Map.of("sent", sent));
    }
}
