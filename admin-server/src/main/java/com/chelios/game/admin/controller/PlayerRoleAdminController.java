package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.PlayerRoleAdminVO;
import com.chelios.game.admin.dto.PlayerRoleUpdateRequest;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.PlayerRoleAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 角色管理接口，提供角色分页查询与等级、货币、状态调整。
 */
@RestController
@RequestMapping("/api/admin/player-roles")
@RequiredArgsConstructor
public class PlayerRoleAdminController {

    private final PlayerRoleAdminService playerRoleAdminService;

    @GetMapping
    @RequirePermission("player:view")
    public ApiResult<PageResult<PlayerRoleAdminVO>> page(@RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "20") int size,
                                                         @RequestParam(required = false) Long serverId,
                                                         @RequestParam(required = false) Long accountId,
                                                         @RequestParam(required = false) String keyword) {
        return ApiResult.ok(playerRoleAdminService.page(page, size, serverId, accountId, keyword));
    }

    @PutMapping("/{roleId}")
    @RequirePermission("player:update")
    @OpLog(module = "角色", action = "修改角色数据")
    public ApiResult<Void> update(@PathVariable long roleId,
                                  @RequestBody PlayerRoleUpdateRequest request) {
        playerRoleAdminService.update(roleId, request);
        return ApiResult.ok();
    }
}
