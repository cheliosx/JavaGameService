package com.chelios.game.admin.controller;

import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.AdminRoleService;
import com.chelios.game.admin.service.GameServerAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.entity.AdminPermission;
import com.chelios.game.common.entity.AdminRole;
import com.chelios.game.common.entity.GameServer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 后台元数据接口，提供渠道、管理员角色、区服等下拉选项与健康检查。
 */
@RestController
@RequestMapping("/api/admin/meta")
@RequiredArgsConstructor
public class MetaAdminController {

    private final GameServerAdminService gameServerAdminService;
    private final AdminRoleService adminRoleService;

    @GetMapping("/channels")
    public ApiResult<List<Map<String, Object>>> channels() {
        return ApiResult.ok(Channel.all().stream()
                .map(channel -> Map.<String, Object>of(
                        "code", channel.getCode(),
                        "label", channel.getLabel(),
                        "thirdParty", channel.isThirdParty()))
                .toList());
    }

    @GetMapping("/servers")
    public ApiResult<List<GameServer>> servers() {
        return ApiResult.ok(gameServerAdminService.listAll());
    }

    @GetMapping("/admin-roles")
    @RequirePermission("admin:user:view")
    public ApiResult<List<AdminRole>> adminRoles() {
        return ApiResult.ok(adminRoleService.list().stream().map(role -> role.role()).toList());
    }

    @GetMapping("/permissions")
    @RequirePermission("admin:role:view")
    public ApiResult<List<AdminPermission>> permissions() {
        return ApiResult.ok(adminRoleService.permissions());
    }

    @GetMapping("/health")
    public ApiResult<Map<String, Object>> health() {
        return ApiResult.ok(Map.of("service", "admin-server", "status", "UP"));
    }
}
