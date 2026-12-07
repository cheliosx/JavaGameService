package com.chelios.game.login.provider;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * 第三方登录 Provider 注册表单元测试，覆盖按渠道路由与未开通渠道异常。
 */
@ExtendWith(MockitoExtension.class)
class ThirdPartyLoginProviderRegistryTest {

    @Mock
    private ThirdPartyLoginProvider provider;

    @Test
    void shouldRouteByChannel() {
        when(provider.channel()).thenReturn(Channel.WECHAT_MINI);
        ThirdPartyLoginProviderRegistry registry = new ThirdPartyLoginProviderRegistry(List.of(provider));

        assertSame(provider, registry.get(Channel.WECHAT_MINI));
    }

    @Test
    void unsupportedChannelShouldThrow() {
        when(provider.channel()).thenReturn(Channel.WECHAT_MINI);
        ThirdPartyLoginProviderRegistry registry = new ThirdPartyLoginProviderRegistry(List.of(provider));

        BizException error = assertThrows(BizException.class, () -> registry.get(Channel.DOUYIN_MINI));
        assertEquals(ErrorCode.CHANNEL_NOT_SUPPORTED, error.getErrorCode());
    }
}
