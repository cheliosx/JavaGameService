package com.chelios.game.admin.control;

import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.common.api.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 本机服务托管与监控接口：查看状态、启动/停止/重启服务、发送测试告警邮件。
 */
@RestController
@RequestMapping("/api/admin/control")
@RequiredArgsConstructor
public class ServiceControlController {

    private final ServerProcessManager processManager;
    private final ServiceHealthMonitor healthMonitor;

    @GetMapping("/status")
    @RequirePermission("dashboard:view")
    public ApiResult<List<ServiceStatusVO>> status() {
        return ApiResult.ok(processManager.statuses());
    }

    @PostMapping("/{name}/start")
    @RequirePermission("server:update")
    @OpLog(module = "服务", action = "启动服务")
    public ApiResult<ServiceStatusVO> start(@PathVariable String name) {
        return ApiResult.ok(processManager.start(name));
    }

    @PostMapping("/{name}/stop")
    @RequirePermission("server:update")
    @OpLog(module = "服务", action = "停止服务")
    public ApiResult<ServiceStatusVO> stop(@PathVariable String name) {
        return ApiResult.ok(processManager.stop(name));
    }

    @PostMapping("/{name}/restart")
    @RequirePermission("server:update")
    @OpLog(module = "服务", action = "重启服务")
    public ApiResult<ServiceStatusVO> restart(@PathVariable String name) {
        return ApiResult.ok(processManager.restart(name));
    }

    @PostMapping("/start-all")
    @RequirePermission("server:update")
    @OpLog(module = "服务", action = "启动全部服务")
    public ApiResult<List<ServiceStatusVO>> startAll() {
        return ApiResult.ok(processManager.startAll());
    }

    @PostMapping("/stop-all")
    @RequirePermission("server:update")
    @OpLog(module = "服务", action = "停止全部服务")
    public ApiResult<List<ServiceStatusVO>> stopAll() {
        return ApiResult.ok(processManager.stopAll());
    }

    @PostMapping("/email/test")
    @RequirePermission("server:update")
    @OpLog(module = "服务", action = "测试告警邮件")
    public ApiResult<Map<String, Object>> testEmail() {
        boolean sent = healthMonitor.sendTestEmail();
        return ApiResult.ok(Map.of("sent", sent));
    }
}
