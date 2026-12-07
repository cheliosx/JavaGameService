package com.chelios.game.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 渠道范围工具单元测试，覆盖归一化、去重、别名与渠道可见性判断。
 */
class ChannelScopesTest {

    @Test
    void blankOrStarShouldMeanAllChannels() {
        assertEquals("*", ChannelScopes.normalize(null));
        assertEquals("*", ChannelScopes.normalize("  "));
        assertEquals("*", ChannelScopes.normalize("*,wechat_mini"));
    }

    @Test
    void shouldNormalizeDeduplicateAndAlias() {
        assertEquals("wechat_mini,douyin_mini", ChannelScopes.normalize("wechat, douyin,wechat_mini"));
    }

    @Test
    void shouldRejectUnknownChannel() {
        assertThrows(RuntimeException.class, () -> ChannelScopes.normalize("wechat,unknown"));
    }

    @Test
    void visibilityShouldMatchChannel() {
        assertTrue(ChannelScopes.visibleTo("*", "wechat_mini"));
        assertTrue(ChannelScopes.visibleTo("wechat_mini,douyin_mini", "douyin_mini"));
        assertFalse(ChannelScopes.visibleTo("douyin_mini", "wechat_mini"));
    }
}
