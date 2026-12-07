package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.PlayerRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 玩家角色表 {@code t_player_role} 的 Mapper，提供角色 CRUD、账号归属查询与区服人数统计。
 */
@Mapper
public interface PlayerRoleMapper extends BaseMapper<PlayerRole> {
}
