package com.vctcn.service.impl;

import com.vctcn.entity.StatItem;
import com.vctcn.mapper.StatsMapper;
import com.vctcn.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员可视化统计业务实现
 */
@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private StatsMapper statsMapper;

    @Override
    public List<StatItem> teamFollowHeat() {
        return statsMapper.teamFollowHeat();
    }

    @Override
    public List<StatItem> playerFollowHeat() {
        return statsMapper.playerFollowHeat();
    }

    @Override
    public List<StatItem> userStats() {
        return statsMapper.userStats();
    }

    @Override
    public List<StatItem> newsViewStats() {
        return statsMapper.newsViewStats();
    }
}
