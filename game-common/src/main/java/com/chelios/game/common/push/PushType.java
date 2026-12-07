package com.chelios.game.common.push;

/**
 * 推送消息类型，客户端按 type 分发 UI。
 */
public enum PushType {
    /** 世界聊天等全服广播。 */
    WORLD_CHAT,
    /** 私聊。 */
    PRIVATE_CHAT,
    /** 新邮件。 */
    MAIL,
    /** 系统提示。 */
    SYSTEM,
    /** 公告。 */
    ANNOUNCEMENT
}
