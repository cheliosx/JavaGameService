package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 公告表 {@code t_announcement} 的 Mapper，提供公告 CRUD 与按渠道、有效期检索能力。
 */
@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {

    /**
     * 按渠道 + 生效时间筛选公告。
     */
    @Select("""
            select * from t_announcement
            where status = 1
              and (channel_scope = '*' or find_in_set(#{channel}, channel_scope))
              and (start_time is null or start_time <= now())
              and (end_time is null or end_time >= now())
            order by priority desc, id desc
            limit #{limit}
            """)
    List<Announcement> selectForChannel(@Param("channel") String channel, @Param("limit") int limit);
}
