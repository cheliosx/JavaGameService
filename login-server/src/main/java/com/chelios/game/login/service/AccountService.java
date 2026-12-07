package com.chelios.game.login.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.util.Inputs;
import com.chelios.game.login.provider.ThirdPartyUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 账号领域服务：注册、第三方建档、状态校验、登录信息刷新。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountMapper accountMapper;
    private final AccountCache accountCache;
    private final PasswordEncoder passwordEncoder;

    public Account findById(long accountId) {
        Account cached = accountCache.getById(accountId);
        if (cached != null) {
            return cached;
        }
        Account account = accountMapper.selectById(accountId);
        if (account != null) {
            accountCache.put(account);
        }
        return account;
    }

    public Account findByExternal(Channel channel, String externalId) {
        Account cached = accountCache.getByExternal(channel.getCode(), externalId);
        if (cached != null) {
            return cached;
        }
        Account account = accountMapper.selectByChannelAndExternalId(channel.getCode(), externalId);
        if (account != null) {
            accountCache.put(account);
        }
        return account;
    }

    public Account findByUsername(String username) {
        Account cached = accountCache.getByExternal(Channel.PASSWORD.getCode(), username);
        if (cached != null) {
            return cached;
        }
        Account account = accountMapper.selectByUsername(username);
        if (account != null) {
            accountCache.put(account);
        }
        return account;
    }

    @Transactional
    public LoginAccount register(String rawUsername, String password, String rawNickname, String ip) {
        String username = Inputs.requireUsername(rawUsername);
        if (findByUsername(username) != null) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }
        Account account = new Account();
        account.setChannel(Channel.PASSWORD.getCode());
        account.setExternalId(username);
        account.setUsername(username);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setNickname(rawNickname == null || rawNickname.isBlank() ? username : rawNickname.trim());
        account.setAvatar("");
        account.setStatus(Account.STATUS_NORMAL);
        account.setRegisterIp(ip == null ? "" : ip);
        try {
            accountMapper.insert(account);
        } catch (DuplicateKeyException e) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }
        accountCache.put(account);
        return new LoginAccount(account, true);
    }

    @Transactional
    public LoginAccount findOrCreateThirdParty(Channel channel, ThirdPartyUser user, String ip) {
        Account existing = findByExternal(channel, user.openId());
        if (existing != null) {
            updateThirdPartyProfile(existing, user);
            return new LoginAccount(existing, false);
        }

        Account account = new Account();
        account.setChannel(channel.getCode());
        account.setExternalId(user.openId());
        account.setUnionId(user.unionId());
        account.setNickname(user.nickname() == null || user.nickname().isBlank()
                ? channel.getLabel() + "玩家" : user.nickname().trim());
        account.setAvatar(user.avatar() == null ? "" : user.avatar());
        account.setStatus(Account.STATUS_NORMAL);
        account.setRegisterIp(ip == null ? "" : ip);
        try {
            accountMapper.insert(account);
            accountCache.put(account);
            return new LoginAccount(account, true);
        } catch (DuplicateKeyException e) {
            // 并发首次登录，回查已存在的账号
            Account raced = accountMapper.selectByChannelAndExternalId(channel.getCode(), user.openId());
            if (raced == null) {
                throw e;
            }
            accountCache.put(raced);
            return new LoginAccount(raced, false);
        }
    }

    /**
     * 昵称/头像变化时更新，避免每次登录都写库。
     */
    private void updateThirdPartyProfile(Account account, ThirdPartyUser user) {
        String nickname = user.nickname() == null ? "" : user.nickname().trim();
        String avatar = user.avatar() == null ? "" : user.avatar();
        boolean nicknameChanged = !nickname.isBlank() && !nickname.equals(account.getNickname());
        boolean avatarChanged = !avatar.isBlank() && !avatar.equals(account.getAvatar());
        if (!nicknameChanged && !avatarChanged) {
            return;
        }
        Account patch = new Account();
        patch.setId(account.getId());
        if (nicknameChanged) {
            patch.setNickname(nickname);
            account.setNickname(nickname);
        }
        if (avatarChanged) {
            patch.setAvatar(avatar);
            account.setAvatar(avatar);
        }
        accountMapper.updateById(patch);
        accountCache.put(account);
    }

    public void touchLogin(Account account, String ip) {
        LocalDateTime now = LocalDateTime.now();
        Account patch = new Account();
        patch.setId(account.getId());
        patch.setLastLoginAt(now);
        patch.setLastLoginIp(ip == null ? "" : ip);
        accountMapper.updateById(patch);
        account.setLastLoginAt(now);
        account.setLastLoginIp(ip == null ? "" : ip);
        accountCache.put(account);
    }

    public void requireActive(Account account) {
        if (account == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        if (account.getStatus() != null && account.getStatus() == Account.STATUS_BANNED) {
            throw new BizException(ErrorCode.ACCOUNT_BANNED);
        }
        if (account.getStatus() != null && account.getStatus() == Account.STATUS_DISABLED) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
    }
}
