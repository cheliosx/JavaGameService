package com.chelios.game.gameserver.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.security.GameContext;
import com.chelios.game.common.service.MailService;
import com.chelios.game.gameserver.dto.PingResponse;
import com.chelios.game.gameserver.dto.RoleLoginResponse;
import com.chelios.game.gameserver.dto.RoleVO;
import com.chelios.game.gameserver.service.AccountService;
import com.chelios.game.gameserver.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 角色接口，提供角色创建、列表、详情、进入游戏、注销与连通性探测。
 */
@RestController
@RequestMapping("/api/game/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final AccountService accountService;
    private final MailService mailService;

    @PostMapping("/create")
    public ApiResult<RoleVO> create(@Valid @RequestBody com.chelios.game.gameserver.dto.CreateRoleRequest request) {
        long accountId = GameContext.accountId();
        accountService.requireActive(accountId);
        return ApiResult.ok(roleService.create(accountId, request));
    }

    @GetMapping("/list")
    public ApiResult<List<RoleVO>> list(@RequestParam(required = false) Long serverId) {
        long accountId = GameContext.accountId();
        accountService.requireActive(accountId);
        return ApiResult.ok(roleService.list(accountId, serverId));
    }

    @GetMapping("/{roleId}")
    public ApiResult<RoleVO> detail(@PathVariable long roleId) {
        long accountId = GameContext.accountId();
        accountService.requireActive(accountId);
        return ApiResult.ok(roleService.detail(roleId, accountId));
    }

    @PostMapping("/login")
    public ApiResult<RoleLoginResponse> login(@Valid @RequestBody com.chelios.game.gameserver.dto.RoleLoginRequest request) {
        long accountId = GameContext.accountId();
        accountService.requireActive(accountId);
        return ApiResult.ok(roleService.login(accountId, request.roleId()));
    }

    @PostMapping("/logout")
    public ApiResult<Void> logout(@RequestBody(required = false) com.chelios.game.gameserver.dto.LogoutRequest request) {
        roleService.logout(GameContext.accountId(), request == null ? null : request.pushToken());
        return ApiResult.ok();
    }

    @GetMapping("/ping")
    public ApiResult<PingResponse> ping() {
        var principal = GameContext.require();
        return ApiResult.ok(new PingResponse(
                String.valueOf(principal.accountId()), principal.channel(),
                principal.nickname(), System.currentTimeMillis()));
    }

    @GetMapping("/unread-mail-count")
    public ApiResult<Map<String, Long>> unreadMailCount() {
        return ApiResult.ok(Map.of("count", mailService.unreadCount(GameContext.accountId())));
    }
}
