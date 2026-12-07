package com.chelios.game.login.dto;

/**
 * 渠道视图对象，描述渠道编码、显示名称及是否为第三方渠道。
 */
public record ChannelVO(String code, String label, boolean thirdParty) {
}
