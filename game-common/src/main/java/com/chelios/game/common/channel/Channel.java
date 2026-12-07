package com.chelios.game.common.channel;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * 登录渠道。新增渠道（Google、iOS、Steam 等）时在此登记并实现 ThirdPartyLoginProvider 即可。
 * dbCode 用于数据库、区服/公告的渠道筛选，保持稳定，不要随展示名称变化。
 */
@Getter
public enum Channel {

    PASSWORD("password", "账号密码", false),
    WECHAT_MINI("wechat_mini", "微信小游戏", true),
    DOUYIN_MINI("douyin_mini", "抖音小游戏", true),
    GOOGLE("google", "Google 账号", true),
    APPLE_IOS("apple_ios", "iOS 登录", true);

    private final String code;
    private final String label;
    private final boolean thirdParty;

    Channel(String code, String label, boolean thirdParty) {
        this.code = code;
        this.label = label;
        this.thirdParty = thirdParty;
    }

    public static Channel fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED);
        }
        String normalized = code.trim().toLowerCase();
        if ("wechat".equals(normalized) || "weixin".equals(normalized) || "wechatmini".equals(normalized)) {
            return WECHAT_MINI;
        }
        if ("douyin".equals(normalized) || "tt".equals(normalized) || "douyinmini".equals(normalized)) {
            return DOUYIN_MINI;
        }
        if ("ios".equals(normalized) || "apple".equals(normalized)) {
            return APPLE_IOS;
        }
        return Arrays.stream(values())
                .filter(c -> c.code.equals(normalized) || c.name().equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "不支持的渠道: " + code));
    }

    public static List<Channel> all() {
        return List.of(values());
    }
}
