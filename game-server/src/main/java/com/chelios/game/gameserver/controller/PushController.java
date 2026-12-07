package com.chelios.game.gameserver.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.security.GameContext;
import com.chelios.game.gameserver.dto.PrivateChatRequest;
import com.chelios.game.gameserver.dto.WorldChatRequest;
import com.chelios.game.gameserver.service.PushService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 游戏服聊天接口，处理世界频道与私聊消息并写入推送队列。
 */
@RestController
@RequestMapping("/api/game/push")
@RequiredArgsConstructor
public class PushController {

    private final PushService pushService;

    @PostMapping("/world-chat")
    public ApiResult<Void> worldChat(@Valid @RequestBody WorldChatRequest request) {
        pushService.worldChat(GameContext.accountId(), request);
        return ApiResult.ok();
    }

    @PostMapping("/private-chat")
    public ApiResult<Void> privateChat(@Valid @RequestBody PrivateChatRequest request) {
        pushService.privateChat(GameContext.accountId(), request);
        return ApiResult.ok();
    }
}
