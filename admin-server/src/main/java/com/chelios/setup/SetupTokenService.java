package com.chelios.setup;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * 首次初始化的一次性令牌，仅打印到启动控制台，防止初始化接口被他人抢先调用。
 */
@Slf4j
@Component
public class SetupTokenService {

    private final String token;

    public SetupTokenService() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        this.token = HexFormat.of().formatHex(bytes);
    }

    @PostConstruct
    void printToken() {
        log.warn("============================================================");
        log.warn("后台首次初始化令牌: {}", token);
        log.warn("请打开 http://127.0.0.1:8084/#/setup 完成初始化配置");
        log.warn("============================================================");
    }

    public boolean verify(String candidate) {
        if (candidate == null) {
            return false;
        }
        return MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),
                candidate.getBytes(StandardCharsets.UTF_8));
    }
}
