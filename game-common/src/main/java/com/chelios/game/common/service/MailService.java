package com.chelios.game.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.PlayerMail;
import com.chelios.game.common.mapper.PlayerMailMapper;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 邮件领域服务，后台补偿与游戏服共用。写库成功后再推送，推送失败不回滚邮件。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {

    private final PlayerMailMapper playerMailMapper;
    private final PushPublisher pushPublisher;

    @Transactional
    public PlayerMail send(long accountId, Long serverId, String title, String content, String mailType) {
        if (title == null || title.isBlank() || content == null || content.isBlank()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "邮件标题和内容不能为空");
        }
        PlayerMail mail = new PlayerMail();
        mail.setAccountId(accountId);
        mail.setServerId(serverId);
        mail.setTitle(title.trim());
        mail.setContent(content);
        mail.setMailType(mailType == null || mailType.isBlank() ? "SYSTEM" : mailType);
        mail.setStatus(PlayerMail.STATUS_UNREAD);
        mail.setCreatedAt(LocalDateTime.now());
        playerMailMapper.insert(mail);

        try {
            pushPublisher.publishPrivate(accountId, PushType.MAIL, null, serverId,
                    "新邮件：" + mail.getTitle(), mail.getTitle(),
                    Map.of("mailId", String.valueOf(mail.getId()), "mailType", mail.getMailType()));
        } catch (Exception e) {
            log.warn("邮件推送失败, mailId={}, accountId={}", mail.getId(), accountId, e);
        }
        return mail;
    }

    public List<PlayerMail> list(long accountId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return playerMailMapper.selectList(new LambdaQueryWrapper<PlayerMail>()
                .eq(PlayerMail::getAccountId, accountId)
                .orderByDesc(PlayerMail::getId)
                .last("limit " + safeLimit));
    }

    @Transactional
    public void markRead(long mailId, long accountId) {
        PlayerMail mail = playerMailMapper.selectById(mailId);
        if (mail == null || !mail.getAccountId().equals(accountId)) {
            throw new BizException(ErrorCode.MAIL_NOT_FOUND);
        }
        if (mail.getStatus() != null && mail.getStatus() == PlayerMail.STATUS_READ) {
            return;
        }
        PlayerMail patch = new PlayerMail();
        patch.setId(mailId);
        patch.setStatus(PlayerMail.STATUS_READ);
        patch.setReadAt(LocalDateTime.now());
        playerMailMapper.updateById(patch);
    }

    public long unreadCount(long accountId) {
        return playerMailMapper.selectCount(new LambdaQueryWrapper<PlayerMail>()
                .eq(PlayerMail::getAccountId, accountId)
                .eq(PlayerMail::getStatus, PlayerMail.STATUS_UNREAD));
    }
}
