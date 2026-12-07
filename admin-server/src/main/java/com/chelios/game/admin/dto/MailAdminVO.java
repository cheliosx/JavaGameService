package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.PlayerMail;

/**
 * 后台邮件视图对象，组合邮件实体与接收账号显示名。
 */
public record MailAdminVO(PlayerMail mail, String accountName) {
}
