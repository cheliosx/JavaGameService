package com.chelios.game.common.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * HMAC 签名单元测试，覆盖规范化字符串、签名验证与防篡改场景。
 */
class HmacSignerTest {

    private static final String SECRET = "test-secret-please-keep-private";
    private static final String ACCESS_ID = "abc123";
    private static final long TS = 1_700_000_000_000L;
    private static final String NONCE = "abcdef123456";

    @Test
    void canonicalStringShouldFollowProtocol() {
        String canonical = HmacSigner.canonical("post", "/api/game/role/list?serverId=1",
                ACCESS_ID, TS, NONCE);
        assertEquals("POST\n/api/game/role/list?serverId=1\nabc123\n1700000000000\nabcdef123456", canonical);
    }

    @Test
    void signatureShouldBeStableAndVerifiable() {
        String canonical = HmacSigner.canonical("GET", "/api/auth/me", ACCESS_ID, TS, NONCE);
        String sign = HmacSigner.signHex(SECRET, canonical);

        assertEquals(64, sign.length());
        assertEquals(sign, HmacSigner.signHex(SECRET, canonical));
        assertTrue(HmacSigner.verifyHex(SECRET, canonical, sign));
        assertTrue(HmacSigner.verifyHex(SECRET, canonical, sign.toUpperCase()));
    }

    @Test
    void tamperedSignatureOrSecretShouldFail() {
        String canonical = HmacSigner.canonical("GET", "/api/auth/me", ACCESS_ID, TS, NONCE);
        String sign = HmacSigner.signHex(SECRET, canonical);

        assertFalse(HmacSigner.verifyHex(SECRET, canonical + "x", sign));
        assertFalse(HmacSigner.verifyHex("another-secret", canonical, sign));
        assertFalse(HmacSigner.verifyHex(SECRET, canonical, null));
    }

    @Test
    void randomSecretsShouldDiffer() {
        assertNotEquals(HmacSigner.randomSecret(), HmacSigner.randomSecret());
        assertEquals(43, HmacSigner.randomSecret().length());
        assertEquals(32, HmacSigner.randomAccessId().length());
    }
}
