package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.MailAdminVO;
import com.chelios.game.admin.dto.MailSendRequest;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.MailAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.PageResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 邮件管理接口，提供邮件发送与发送记录分页查询。
 */
@RestController
@RequestMapping("/api/admin/mails")
@RequiredArgsConstructor
public class MailAdminController {

    private final MailAdminService mailAdminService;

    @GetMapping
    @RequirePermission("mail:send")
    public ApiResult<PageResult<MailAdminVO>> page(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int size,
                                                   @RequestParam(required = false) Long accountId,
                                                   @RequestParam(required = false) String keyword) {
        return ApiResult.ok(mailAdminService.page(page, size, accountId, keyword));
    }

    @PostMapping("/send")
    @RequirePermission("mail:send")
    @OpLog(module = "邮件", action = "发送补偿邮件")
    public ApiResult<Map<String, Long>> send(@Valid @RequestBody MailSendRequest request) {
        return ApiResult.ok(Map.of("mailId", mailAdminService.send(request)));
    }
}
