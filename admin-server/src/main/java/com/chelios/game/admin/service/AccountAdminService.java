package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.admin.dto.AccountDetailVO;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.cache.CacheEvictPublisher;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.entity.PlayerRole;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountAdminService {

    private final AccountMapper accountMapper;
    private final PlayerRoleMapper playerRoleMapper;
    private final CacheEvictPublisher cacheEvictPublisher;

    public PageResult<Account> page(int pageNo, int pageSize, String channel, String keyword, Integer status) {
        LambdaQueryWrapper<Account> query = new LambdaQueryWrapper<>();
        if (channel != null && !channel.isBlank()) {
            query.eq(Account::getChannel, channel);
        }
        if (status != null) {
            query.eq(Account::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            String value = keyword.trim();
            query.and(wrapper -> wrapper
                    .like(Account::getUsername, value)
                    .or().like(Account::getNickname, value)
                    .or().like(Account::getExternalId, value));
        }
        query.orderByDesc(Account::getId);
        Page<Account> page = accountMapper.selectPage(new Page<>(normalizePage(pageNo), normalizeSize(pageSize)), query);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    public AccountDetailVO detail(long accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        List<PlayerRole> roles = playerRoleMapper.selectList(new LambdaQueryWrapper<PlayerRole>()
                .eq(PlayerRole::getAccountId, accountId)
                .orderByDesc(PlayerRole::getId));
        return new AccountDetailVO(account, roles);
    }

    @Transactional
    public void updateStatus(long accountId, int status) {
        if (status != Account.STATUS_NORMAL && status != Account.STATUS_BANNED
                && status != Account.STATUS_DISABLED) {
            throw new BizException(ErrorCode.PARAM_INVALID, "账号状态不合法");
        }
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        Account patch = new Account();
        patch.setId(accountId);
        patch.setStatus(status);
        accountMapper.updateById(patch);
        cacheEvictPublisher.evictAccount(accountId);
    }

    private long normalizePage(int pageNo) {
        return Math.max(1, pageNo);
    }

    private long normalizeSize(int pageSize) {
        return Math.min(Math.max(1, pageSize), 100);
    }
}
