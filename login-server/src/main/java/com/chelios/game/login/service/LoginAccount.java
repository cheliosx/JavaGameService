package com.chelios.game.login.service;

import com.chelios.game.common.entity.Account;

/**
 * 登录成功后返回账号与是否首次创建。
 */
public record LoginAccount(Account account, boolean newUser) {
}
