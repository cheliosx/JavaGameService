package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.PlayerMail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 玩家邮件表 {@code t_player_mail} 的 Mapper，提供邮件写入、分页查询与未读统计。
 */
@Mapper
public interface PlayerMailMapper extends BaseMapper<PlayerMail> {
}
