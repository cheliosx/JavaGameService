package com.chelios.game.login.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.login.dto.ClientConfigRequest;
import com.chelios.game.login.dto.ClientConfigResponse;
import com.chelios.game.login.service.ClientConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户端启动配置接口，匿名请求，按渠道/平台/推广参数返回服务器域名与配置。
 */
@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
public class ClientConfigController {

    private final ClientConfigService clientConfigService;

    @PostMapping("/config")
    public ApiResult<ClientConfigResponse> config(@Valid @RequestBody(required = false) ClientConfigRequest request) {
        return ApiResult.ok(clientConfigService.resolve(request));
    }
}
