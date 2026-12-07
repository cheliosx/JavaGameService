package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.GameServerRequest;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.GameServerAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.GameServer;
import jakarta.validation.Valid;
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
 * 区服管理接口，提供区服分页、新建、编辑与删除。
 */
@RestController
@RequestMapping("/api/admin/servers")
@RequiredArgsConstructor
public class GameServerAdminController {

    private final GameServerAdminService gameServerAdminService;

    @GetMapping
    @RequirePermission("server:view")
    public ApiResult<PageResult<GameServer>> page(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) Integer status) {
        return ApiResult.ok(gameServerAdminService.page(page, size, keyword, status));
    }

    @GetMapping("/all")
    @RequirePermission("server:view")
    public ApiResult<List<GameServer>> all() {
        return ApiResult.ok(gameServerAdminService.listAll());
    }

    @PostMapping
    @RequirePermission("server:create")
    @OpLog(module = "区服", action = "新建区服")
    public ApiResult<GameServer> create(@Valid @RequestBody GameServerRequest request) {
        return ApiResult.ok(gameServerAdminService.create(request));
    }

    @PutMapping("/{serverId}")
    @RequirePermission("server:update")
    @OpLog(module = "区服", action = "编辑区服")
    public ApiResult<Void> update(@PathVariable long serverId,
                                  @Valid @RequestBody GameServerRequest request) {
        gameServerAdminService.update(serverId, request);
        return ApiResult.ok();
    }

    @DeleteMapping("/{serverId}")
    @RequirePermission("server:delete")
    @OpLog(module = "区服", action = "删除区服")
    public ApiResult<Void> delete(@PathVariable long serverId) {
        gameServerAdminService.delete(serverId);
        return ApiResult.ok();
    }
}
