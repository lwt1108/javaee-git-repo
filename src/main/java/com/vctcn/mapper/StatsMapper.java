package com.vctcn.mapper;

import com.vctcn.entity.StatItem;

import java.util.List;

/**
 * 管理员可视化统计数据访问接口
 */
public interface StatsMapper {

    /** 战队特别关心热度排行 */
    List<StatItem> teamFollowHeat();

    /** 选手特别关心热度排行 */
    List<StatItem> playerFollowHeat();

    /** 用户数量统计：总数、角色、状态 */
    List<StatItem> userStats();

    /** 资讯浏览量统计 */
    List<StatItem> newsViewStats();
}
