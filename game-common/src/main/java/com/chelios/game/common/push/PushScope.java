package com.chelios.game.common.push;

/**
 * 推送范围枚举，区分全局广播与按玩家定向投递，决定离线消息是否落库。
 */
public enum PushScope {
    GLOBAL,
    PRIVATE
}
