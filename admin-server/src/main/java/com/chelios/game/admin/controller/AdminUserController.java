package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.AdminUserCreateRequest;
import com.chelios.game.admin.dto.AdminUserUpdateRequest;
import com.chelios.game.admin.dto.AdminUserVO;
import com.chelios.game.admin.dto.ResetPasswordRequest;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.AdminUserService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.PageResult;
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

/**
 * 后台管理员接口，提供管理员分页、创建、编辑、删除与重置密码。
 */
@RestController
@RequestMapping("/api/admin/admin-users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    @RequirePermission("admin:user:view")
    public ApiResult<PageResult<AdminUserVO>> page(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int size,
                                                   @RequestParam(required = false) String keyword) {
        return ApiResult.ok(adminUserService.page(page, size, keyword));
    }

    @PostMapping
    @RequirePermission("admin:user:create")
    @OpLog(module = "管理员", action = "新建管理员")
    public ApiResult<AdminUserVO> create(@Valid @RequestBody AdminUserCreateRequest request) {
        return ApiResult.ok(adminUserService.create(request));
    }

    @PutMapping("/{userId}")
    @RequirePermission("admin:user:update")
    @OpLog(module = "管理员", action = "编辑管理员")
    public ApiResult<Void> update(@PathVariable long userId,
                                  @RequestBody AdminUserUpdateRequest request) {
        adminUserService.update(userId, request);
        return ApiResult.ok();
    }

    @DeleteMapping("/{userId}")
    @RequirePermission("admin:user:delete")
    @OpLog(module = "管理员", action = "删除管理员")
    public ApiResult<Void> delete(@PathVariable long userId) {
        adminUserService.delete(userId);
        return ApiResult.ok();
    }

    @PostMapping("/{userId}/reset-password")
    @RequirePermission("admin:user:update")
    @OpLog(module = "管理员", action = "重置管理员密码")
    public ApiResult<Void> resetPassword(@PathVariable long userId,
                                         @Valid @RequestBody ResetPasswordRequest request) {
        adminUserService.resetPassword(userId, request.password());
        return ApiResult.ok();
    }
}
