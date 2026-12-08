package com.chelios.game.admin.deploy;

import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.entity.DeployJob;
import com.chelios.game.common.entity.DeployRelease;
import com.chelios.game.common.entity.DeployServer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分布式发布控制台：维护目标服务器、制品版本并创建发布任务。
 */
@RestController
@RequestMapping("/api/admin/deploy")
@RequiredArgsConstructor
public class DeployAdminController {

    private final DeployAdminService deployService;

    @GetMapping("/servers")
    @RequirePermission("deploy:view")
    public ApiResult<List<DeployServer>> servers() {
        return ApiResult.ok(deployService.servers());
    }

    @PostMapping("/servers")
    @RequirePermission("deploy:manage")
    @OpLog(module = "发布", action = "新增发布服务器")
    public ApiResult<DeployServer> createServer(@RequestBody DeployServer server) {
        return ApiResult.ok(deployService.createServer(server));
    }

    @PutMapping("/servers/{id}")
    @RequirePermission("deploy:manage")
    @OpLog(module = "发布", action = "编辑发布服务器")
    public ApiResult<DeployServer> updateServer(@PathVariable Long id, @RequestBody DeployServer server) {
        return ApiResult.ok(deployService.updateServer(id, server));
    }

    @GetMapping("/releases")
    @RequirePermission("deploy:view")
    public ApiResult<List<DeployRelease>> releases() {
        return ApiResult.ok(deployService.releases());
    }

    @PostMapping("/releases")
    @RequirePermission("deploy:manage")
    @OpLog(module = "发布", action = "登记发布版本")
    public ApiResult<DeployRelease> createRelease(@RequestBody DeployRelease release) {
        return ApiResult.ok(deployService.createRelease(release));
    }

    @GetMapping("/jobs")
    @RequirePermission("deploy:view")
    public ApiResult<List<DeployJob>> jobs() {
        return ApiResult.ok(deployService.jobs());
    }

    @GetMapping("/jobs/{id}")
    @RequirePermission("deploy:view")
    public ApiResult<DeployJob> job(@PathVariable Long id) {
        return ApiResult.ok(deployService.job(id));
    }

    @PostMapping("/jobs")
    @RequirePermission("deploy:execute")
    @OpLog(module = "发布", action = "创建发布任务")
    public ApiResult<DeployJob> createJob(@RequestBody DeployJobRequest request) {
        return ApiResult.ok(deployService.createJob(request));
    }
}
