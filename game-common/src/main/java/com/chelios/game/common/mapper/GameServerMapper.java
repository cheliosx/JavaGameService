package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.GameServer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 区服表 {@code t_game_server} 的 Mapper，提供区服 CRUD 与按渠道可见范围查询。
 */
@Mapper
public interface GameServerMapper extends BaseMapper<GameServer> {

    /**
     * 按渠道筛选开放中的区服，channel_scope=* 表示全渠道。
     */
    @Select("""
            select * from t_game_server
            where status = 1
              and (channel_scope = '*' or find_in_set(#{channel}, channel_scope))
            order by sort_order asc, id asc
            """)
    List<GameServer> selectOpenForChannel(@Param("channel") String channel);
}
