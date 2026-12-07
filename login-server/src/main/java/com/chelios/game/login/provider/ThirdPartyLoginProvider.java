package com.chelios.game.login.provider;

import com.chelios.game.common.channel.Channel;

/**
 * 第三方登录扩展点。
 *
 * <p>新增渠道步骤：</p>
 * <ol>
 *   <li>在 {@link Channel} 枚举登记渠道 code；</li>
 *   <li>实现本接口并标注 {@code @Component}，注册进 Registry；</li>
 *   <li>在 LoginProperties 增加对应 appId/secret 配置；</li>
 *   <li>客户端调用 {@code POST /api/auth/login/third/{channel}}，无需改动 Controller。</li>
 * </ol>
 */
public interface ThirdPartyLoginProvider {

    Channel channel();

    /**
     * 使用平台 code 换取 openId 并规范化用户资料。失败时抛出 BizException。
     */
    ThirdPartyUser login(ThirdPartyLoginRequest request);
}
