package com.chelios.game.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * 请求签名工具。
 *
 * <pre>
 * canonical = METHOD + "\n" + pathWithQuery + "\n" + accessId + "\n" + timestamp + "\n" + nonce
 * sign      = hex(HMAC-SHA256(secret, canonical))
 * </pre>
 */
public final class HmacSigner {

    private static final String ALGORITHM = "HmacSHA256";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private HmacSigner() {
    }

    public static String canonical(String method, String pathWithQuery, String accessId, long timestamp, String nonce) {
        return method.toUpperCase() + "\n" + pathWithQuery + "\n" + accessId + "\n" + timestamp + "\n" + nonce;
    }

    public static String signHex(String secret, String canonical) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM));
            return HexFormat.of().formatHex(mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC 签名失败", e);
        }
    }

    public static boolean verifyHex(String secret, String canonical, String expectedSign) {
        if (secret == null || expectedSign == null) {
            return false;
        }
        byte[] actual = signHex(secret, canonical).getBytes(StandardCharsets.UTF_8);
        byte[] expected = expectedSign.toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actual, expected);
    }

    public static String randomSecret() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return URL_ENCODER.encodeToString(bytes);
    }

    public static String randomAccessId() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    /**
     * 推送连接令牌等一次性随机串。
     */
    public static String randomToken() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return URL_ENCODER.encodeToString(bytes);
    }
}
