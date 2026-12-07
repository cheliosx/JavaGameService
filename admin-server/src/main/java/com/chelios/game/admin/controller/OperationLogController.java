package com.chelios.game.admin.controller;

import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.LogAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.AdminOperationLog;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 操作日志接口，提供后台审计日志的分页检索。
 */
@RestController
@RequestMapping("/api/admin/operation-logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final LogAdminService logAdminService;

    @GetMapping
    @RequirePermission("log:view")
    public ApiResult<PageResult<AdminOperationLog>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ApiResult.ok(logAdminService.page(page, size, module, keyword, start, end));
    }
}
