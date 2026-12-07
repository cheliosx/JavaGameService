package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.Account;
import com.chelios.game.common.entity.PlayerRole;

import java.util.List;

public record AccountDetailVO(Account account, List<PlayerRole> roles) {
}
