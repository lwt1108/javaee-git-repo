package com.vctcn.service;

import com.vctcn.entity.StatItem;

import java.util.List;

/**
 * 管理员可视化统计业务接口
 */
public interface StatsService {

    List<StatItem> teamFollowHeat();

    List<StatItem> playerFollowHeat();

    List<StatItem> userStats();

    List<StatItem> newsViewStats();
}
