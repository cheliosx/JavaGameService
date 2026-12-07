package com.chelios.game.login.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.dto.ServerVO;
import com.chelios.game.login.service.ServerListService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 登录服区服接口，按渠道返回可见区服列表。
 */
@RestController
@RequestMapping("/api/servers")
@RequiredArgsConstructor
public class ServerController {

    private final ServerListService serverListService;

    /**
     * 按渠道返回可见区服。channel 使用渠道 code，例如 wechat_mini / douyin_mini / password。
     */
    @GetMapping
    public ApiResult<List<ServerVO>> list(@RequestParam(defaultValue = "password") String channel) {
        return ApiResult.ok(serverListService.list(Channel.fromCode(channel)));
    }
}
