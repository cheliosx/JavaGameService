package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.DashboardVO;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.DashboardService;
import com.chelios.game.common.api.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营仪表盘接口，汇总账号、角色、区服、公告与在线数据。
 */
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
