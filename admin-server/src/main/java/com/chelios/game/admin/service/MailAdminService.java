package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.admin.dto.MailAdminVO;
import com.chelios.game.admin.dto.MailSendRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.entity.PlayerMail;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.mapper.PlayerMailMapper;
import com.chelios.game.common.service.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MailAdminService {

    private final PlayerMailMapper playerMailMapper;
    private final AccountMapper accountMapper;
    private final MailService mailService;

    public PageResult<MailAdminVO> page(int pageNo, int pageSize, Long accountId, String keyword) {
        LambdaQueryWrapper<PlayerMail> query = new LambdaQueryWrapper<>();
        if (accountId != null) {
            query.eq(PlayerMail::getAccountId, accountId);
        }
        if (keyword != null && !keyword.isBlank()) {
            query.like(PlayerMail::getTitle, keyword.trim());
        }
        query.orderByDesc(PlayerMail::getId);
        Page<PlayerMail> page = playerMailMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);

        List<Long> accountIds = page.getRecords().stream().map(PlayerMail::getAccountId)
                .distinct().toList();
        Map<Long, Account> accounts = new HashMap<>();
        if (!accountIds.isEmpty()) {
            for (Account account : accountMapper.selectBatchIds(accountIds)) {
                accounts.put(account.getId(), account);
            }
        }
        List<MailAdminVO> records = page.getRecords().stream().map(mail -> {
            Account account = accounts.get(mail.getAccountId());
            String name = account == null ? "" : (account.getUsername() == null
                    ? account.getNickname() : account.getUsername());
            return new MailAdminVO(mail, name);
        }).toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    public Long send(MailSendRequest request) {
        Account account = accountMapper.selectById(request.accountId());
        if (account == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        PlayerMail mail = mailService.send(request.accountId(), request.serverId(),
                request.title(), request.content(), request.mailType());
        return mail.getId();
    }
}
