package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.AccountDetailVO;
import com.chelios.game.admin.dto.AccountStatusRequest;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.AccountAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.Account;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号管理接口，提供账号分页查询、详情查看与封禁、解封、禁用操作。
 */
@RestController
@RequestMapping("/api/admin/accounts")
@RequiredArgsConstructor
public class AccountAdminController {

    private final AccountAdminService accountAdminService;

    @GetMapping
    @RequirePermission("account:view")
    public ApiResult<PageResult<Account>> page(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "20") int size,
                                               @RequestParam(required = false) String channel,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Integer status) {
        return ApiResult.ok(accountAdminService.page(page, size, channel, keyword, status));
    }

    @GetMapping("/{accountId}")
    @RequirePermission("account:view")
    public ApiResult<AccountDetailVO> detail(@PathVariable long accountId) {
        return ApiResult.ok(accountAdminService.detail(accountId));
    }

    @PostMapping("/{accountId}/status")
    @RequirePermission("account:update")
    @OpLog(module = "账号", action = "修改账号状态")
    public ApiResult<Void> updateStatus(@PathVariable long accountId,
                                        @Valid @RequestBody AccountStatusRequest request) {
        accountAdminService.updateStatus(accountId, request.status());
        return ApiResult.ok();
    }
}
