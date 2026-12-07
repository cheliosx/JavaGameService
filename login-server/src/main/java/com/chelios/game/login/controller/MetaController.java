package com.chelios.game.login.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.dto.ChannelVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 登录服元数据接口，输出渠道字典与健康状态。
 */
@RestController
@RequestMapping("/api/meta")
public class MetaController {

    @GetMapping("/channels")
    public ApiResult<List<ChannelVO>> channels() {
        return ApiResult.ok(Channel.all().stream()
                .map(channel -> new ChannelVO(channel.getCode(), channel.getLabel(), channel.isThirdParty()))
                .toList());
    }

    @GetMapping("/health")
    public ApiResult<Map<String, Object>> health() {
        return ApiResult.ok(Map.of("service", "login-server", "status", "UP"));
    }
}
