package com.chelios.game.admin.controller;

import com.chelios.game.common.api.ApiResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 正常模式下告知前端：后台已完成初始化，不需要进入 setup 页面。
 */
@RestController
@RequestMapping("/api/setup")
public class SetupStatusController {

    @GetMapping("/status")
    public ApiResult<Map<String, Object>> status() {
        return ApiResult.ok(Map.of("required", false, "initialized", true, "mode", "normal"));
    }
}
