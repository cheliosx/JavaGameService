package com.chelios.game.admin.controller;

import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.ClientConfigAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.entity.ClientConfigRule;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 客户端启动配置规则管理接口。
 */
@RestController
@RequestMapping("/api/admin/client-configs")
@RequiredArgsConstructor
public class ClientConfigAdminController {

    private final ClientConfigAdminService service;

    @GetMapping
    @RequirePermission("clientconfig:view")
    public ApiResult<List<ClientConfigRule>> list() {
        return ApiResult.ok(service.list());
    }

    @PostMapping
    @RequirePermission("clientconfig:update")
    @OpLog(module = "客户端配置", action = "新建客户端配置")
    public ApiResult<ClientConfigRule> create(@RequestBody ClientConfigRule rule) {
        return ApiResult.ok(service.create(rule));
    }

    @PutMapping("/{id}")
    @RequirePermission("clientconfig:update")
    @OpLog(module = "客户端配置", action = "编辑客户端配置")
    public ApiResult<ClientConfigRule> update(@PathVariable Long id, @RequestBody ClientConfigRule rule) {
        return ApiResult.ok(service.update(id, rule));
    }

    @PostMapping("/{id}/status")
    @RequirePermission("clientconfig:update")
    @OpLog(module = "客户端配置", action = "上下线客户端配置")
    public ApiResult<Void> updateStatus(@PathVariable Long id, @RequestParam int status) {
        service.updateStatus(id, status);
        return ApiResult.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePermission("clientconfig:update")
    @OpLog(module = "客户端配置", action = "删除客户端配置")
    public ApiResult<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResult.ok();
    }
}
