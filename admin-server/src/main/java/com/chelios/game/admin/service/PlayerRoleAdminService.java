package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.admin.dto.PlayerRoleAdminVO;
import com.chelios.game.admin.dto.PlayerRoleUpdateRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.cache.CacheEvictPublisher;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.entity.PlayerRole;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlayerRoleAdminService {

    private final PlayerRoleMapper playerRoleMapper;
    private final AccountMapper accountMapper;
    private final CacheEvictPublisher cacheEvictPublisher;

    public PageResult<PlayerRoleAdminVO> page(int pageNo, int pageSize, Long serverId, Long accountId, String keyword) {
        LambdaQueryWrapper<PlayerRole> query = new LambdaQueryWrapper<>();
        if (serverId != null) {
            query.eq(PlayerRole::getServerId, serverId);
        }
        if (accountId != null) {
            query.eq(PlayerRole::getAccountId, accountId);
        }
        if (keyword != null && !keyword.isBlank()) {
            query.like(PlayerRole::getName, keyword.trim());
        }
        query.orderByDesc(PlayerRole::getId);
        Page<PlayerRole> page = playerRoleMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);

        List<Long> accountIds = page.getRecords().stream()
                .map(PlayerRole::getAccountId).distinct().toList();
        Map<Long, Account> accounts = new HashMap<>();
        if (!accountIds.isEmpty()) {
            for (Account account : accountMapper.selectBatchIds(accountIds)) {
                accounts.put(account.getId(), account);
            }
        }
        List<PlayerRoleAdminVO> records = page.getRecords().stream().map(role -> {
            Account account = accounts.get(role.getAccountId());
            return new PlayerRoleAdminVO(
                    role.getId(), role.getAccountId(),
                    account == null ? "" : (account.getUsername() == null ? account.getNickname() : account.getUsername()),
                    account == null ? "" : account.getNickname(),
                    role.getServerId(), role.getName(), role.getLevel(), role.getExp(),
                    role.getGold(), role.getDiamond(), role.getStatus(),
                    role.getCreatedAt(), role.getLastLoginAt());
        }).toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    @Transactional
    public void update(long roleId, PlayerRoleUpdateRequest request) {
        PlayerRole role = playerRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(ErrorCode.ROLE_NOT_FOUND);
        }
        PlayerRole patch = new PlayerRole();
        patch.setId(roleId);
        if (request.level() != null) {
            if (request.level() < 1 || request.level() > 999) {
                throw new BizException(ErrorCode.PARAM_INVALID, "等级需在 1-999 之间");
            }
            patch.setLevel(request.level());
        }
        if (request.exp() != null) {
            patch.setExp(Math.max(0, request.exp()));
        }
        if (request.gold() != null) {
            patch.setGold(Math.max(0, request.gold()));
        }
        if (request.diamond() != null) {
            patch.setDiamond(Math.max(0, request.diamond()));
        }
        if (request.status() != null) {
            if (request.status() != 0 && request.status() != 1) {
                throw new BizException(ErrorCode.PARAM_INVALID, "角色状态不合法");
            }
            patch.setStatus(request.status());
        }
        playerRoleMapper.updateById(patch);
        cacheEvictPublisher.evictRole(roleId);
        cacheEvictPublisher.evictAccount(role.getAccountId());
    }
}
