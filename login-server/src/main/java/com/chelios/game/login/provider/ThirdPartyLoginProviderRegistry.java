package com.chelios.game.login.provider;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 第三方登录 Provider 注册表，按渠道路由。
 */
@Component
public class ThirdPartyLoginProviderRegistry {

    private final Map<Channel, ThirdPartyLoginProvider> providers = new EnumMap<>(Channel.class);

    public ThirdPartyLoginProviderRegistry(List<ThirdPartyLoginProvider> providerList) {
        for (ThirdPartyLoginProvider provider : providerList) {
            providers.put(provider.channel(), provider);
        }
    }

    public ThirdPartyLoginProvider get(Channel channel) {
        ThirdPartyLoginProvider provider = providers.get(channel);
        if (provider == null) {
            throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "渠道暂未开通登录: " + channel.getLabel());
        }
        return provider;
    }
}
