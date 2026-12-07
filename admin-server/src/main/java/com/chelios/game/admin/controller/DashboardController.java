package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.DashboardVO;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.DashboardService;
import com.chelios.game.common.api.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    @RequirePermission("dashboard:view")
    public ApiResult<DashboardVO> dashboard() {
        return ApiResult.ok(dashboardService.overview());
    }
}
