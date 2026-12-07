package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.GlobalPushRequest;
import com.chelios.game.admin.dto.UserPushRequest;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.PushAdminService;
import com.chelios.game.common.api.ApiResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 推送管理接口，提供全服推送与按账号定向推送。
 */
@RestController
@RequestMapping("/api/admin/push")
@RequiredArgsConstructor
public class PushAdminController {

    private final PushAdminService pushAdminService;

    @PostMapping("/global")
    @RequirePermission("push:send")
    @OpLog(module = "推送", action = "全服推送")
    public ApiResult<Void> global(@Valid @RequestBody GlobalPushRequest request) {
        pushAdminService.global(request);
        return ApiResult.ok();
    }

    @PostMapping("/user")
    @RequirePermission("push:send")
    @OpLog(module = "推送", action = "定向推送")
    public ApiResult<Void> toUser(@Valid @RequestBody UserPushRequest request) {
        pushAdminService.toUser(request);
        return ApiResult.ok();
    }
}
