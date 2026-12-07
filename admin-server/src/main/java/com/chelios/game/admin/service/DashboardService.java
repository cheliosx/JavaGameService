package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chelios.game.admin.dto.DashboardVO;
import com.chelios.game.common.entity.Announcement;
import com.chelios.game.common.entity.LoginLog;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.mapper.AnnouncementMapper;
import com.chelios.game.common.mapper.GameServerMapper;
import com.chelios.game.common.mapper.LoginLogMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import com.chelios.game.common.redis.RedisKeys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AccountMapper accountMapper;
    private final PlayerRoleMapper playerRoleMapper;
    private final GameServerMapper gameServerMapper;
    private final AnnouncementMapper announcementMapper;
    private final LoginLogMapper loginLogMapper;
    private final StringRedisTemplate redisTemplate;

    public DashboardVO overview() {
        LocalDateTime today = LocalDate.now().atStartOfDay();

        long accountCount = accountMapper.selectCount(null);
        long roleCount = playerRoleMapper.selectCount(null);
        long serverCount = gameServerMapper.selectCount(null);
        long activeAnnouncementCount = announcementMapper.selectCount(
                new LambdaQueryWrapper<Announcement>().eq(Announcement::getStatus, 1));
        long todayRegisterCount = accountMapper.selectCount(
                new LambdaQueryWrapper<com.chelios.game.common.entity.Account>()
                        .ge(com.chelios.game.common.entity.Account::getCreatedAt, today));
        long todayLoginCount = loginLogMapper.selectCount(
                new LambdaQueryWrapper<LoginLog>()
                        .eq(LoginLog::getSuccess, true)
                        .ge(LoginLog::getCreatedAt, today));

        long onlineCount = 0;
        try {
            String value = redisTemplate.opsForValue().get(RedisKeys.PUSH_ONLINE_COUNT);
            if (value != null) {
                onlineCount = Long.parseLong(value);
            }
        } catch (Exception e) {
            log.debug("读取在线人数失败: {}", e.getMessage());
        }

        List<Announcement> recent = announcementMapper.selectList(
                new LambdaQueryWrapper<Announcement>()
                        .orderByDesc(Announcement::getPriority)
                        .orderByDesc(Announcement::getId)
                        .last("limit 5"));

        return new DashboardVO(accountCount, roleCount, serverCount, activeAnnouncementCount,
                todayRegisterCount, todayLoginCount, onlineCount, recent);
    }
}
