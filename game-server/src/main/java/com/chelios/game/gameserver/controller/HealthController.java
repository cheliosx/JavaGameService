package com.chelios.game.gameserver.controller;

import com.chelios.game.common.api.ApiResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 游戏服健康检查接口，用于存活探测与网关探活。
 */
@RestController
@RequestMapping("/api/game")
public class HealthController {

    /**
     * 健康检查，供负载均衡使用，不需要签名。
     */
    @GetMapping("/health")
    public ApiResult<Map<String, Object>> health() {
        return ApiResult.ok(Map.of("service", "game-server", "status", "UP"));
    }
}
