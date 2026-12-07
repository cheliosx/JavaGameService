package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.Account;
import com.chelios.game.common.entity.PlayerRole;

import java.util.List;

/**
 * 账号详情视图对象，聚合账号基础信息与其名下角色列表。
 */
public record AccountDetailVO(Account account, List<PlayerRole> roles) {
}
