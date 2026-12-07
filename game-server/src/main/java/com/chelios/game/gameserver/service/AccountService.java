package com.chelios.game.gameserver.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.mapper.AccountMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 游戏服账号只读服务：签名校验通过后，进一步确认账号状态。
 */
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountMapper accountMapper;
    private final AccountCache accountCache;

    public Account findById(long accountId) {
        Account cached = accountCache.get(accountId);
        if (cached != null) {
            return cached;
        }
        Account account = accountMapper.selectById(accountId);
        if (account != null) {
            accountCache.put(account);
        }
        return account;
    }

    public Account requireActive(long accountId) {
        Account account = findById(accountId);
        if (account == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "账号不存在");
        }
        if (account.getStatus() != null && account.getStatus() == Account.STATUS_BANNED) {
            throw new BizException(ErrorCode.ACCOUNT_BANNED);
        }
        if (account.getStatus() != null && account.getStatus() == Account.STATUS_DISABLED) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
        return account;
    }
}
