package com.chelios.game.common.channel;

import com.chelios.game.common.api.BizException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 渠道枚举单元测试，覆盖渠道编码、别名解析与非法渠道校验。
 */
class ChannelTest {

    @Test
    void shouldResolveAliases() {
        assertEquals(Channel.WECHAT_MINI, Channel.fromCode("wechat"));
        assertEquals(Channel.WECHAT_MINI, Channel.fromCode("WEIXIN"));
        assertEquals(Channel.DOUYIN_MINI, Channel.fromCode("douyin"));
        assertEquals(Channel.APPLE_IOS, Channel.fromCode("ios"));
        assertEquals(Channel.PASSWORD, Channel.fromCode("password"));
    }

    @Test
    void shouldResolveEnumName() {
        assertEquals(Channel.WECHAT_MINI, Channel.fromCode("WECHAT_MINI"));
        assertTrue(Channel.WECHAT_MINI.isThirdParty());
        assertTrue(!Channel.PASSWORD.isThirdParty());
    }

    @Test
    void unknownChannelShouldThrow() {
        assertThrows(BizException.class, () -> Channel.fromCode("unknown"));
        assertThrows(BizException.class, () -> Channel.fromCode(""));
        assertThrows(BizException.class, () -> Channel.fromCode(null));
    }
}
