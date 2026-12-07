package com.chelios.game.gameserver.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.entity.PlayerMail;
import com.chelios.game.common.security.GameContext;
import com.chelios.game.common.service.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 游戏服邮件接口，提供邮件列表、未读统计与标记已读。
 */
@RestController
@RequestMapping("/api/game/mail")
@RequiredArgsConstructor
public class MailController {

    private final MailService mailService;

    @GetMapping("/list")
    public ApiResult<List<PlayerMail>> list(@RequestParam(defaultValue = "50") int limit) {
        return ApiResult.ok(mailService.list(GameContext.accountId(), limit));
    }

    @PostMapping("/{mailId}/read")
    public ApiResult<Void> markRead(@PathVariable long mailId) {
        mailService.markRead(mailId, GameContext.accountId());
        return ApiResult.ok();
    }
}
