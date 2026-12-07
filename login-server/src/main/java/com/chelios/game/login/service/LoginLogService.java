package com.chelios.game.login.service;

import com.chelios.game.common.entity.LoginLog;
import com.chelios.game.common.mapper.LoginLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 登录流水。日志表写入失败不影响主登录流程。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginLogService {

    private final LoginLogMapper loginLogMapper;

    public void record(Long accountId, String channel, String ip, String userAgent,
                       boolean success, String reason) {
        try {
            LoginLog log = new LoginLog();
            log.setAccountId(accountId);
            log.setChannel(channel);
            log.setIp(ip);
            log.setUserAgent(userAgent);
            log.setSuccess(success);
            log.setReason(reason);
            log.setCreatedAt(LocalDateTime.now());
            loginLogMapper.insert(log);
        } catch (Exception e) {
            log.warn("登录日志写入失败: channel={}, accountId={}", channel, accountId, e);
        }
    }
}
