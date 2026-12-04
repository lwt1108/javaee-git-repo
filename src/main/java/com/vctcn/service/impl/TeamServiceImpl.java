package com.vctcn.service.impl;

import com.vctcn.entity.Team;
import com.vctcn.mapper.MatchMapper;
import com.vctcn.mapper.TeamMapper;
import com.vctcn.mapper.UserFollowMapper;
import com.vctcn.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 战队业务实现
 */
@Service
public class TeamServiceImpl implements TeamService {

    @Autowired
    private TeamMapper teamMapper;

    @Autowired
    private MatchMapper matchMapper;

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Override
    public List<Team> listAll() {
        return teamMapper.listAll();
    }

    @Override
    public Team findById(Long id) {
        return teamMapper.findById(id);
    }

    @Override
    @Transactional
    public void save(Team team) {
        // region 由 Mapper 固定写为 "VCT CN联赛"，不接受前端传值
        if (team.getId() == null) {
            if (team.getLogo() == null || team.getLogo().trim().isEmpty()) {
                team.setLogo("/images/teams/default.svg");
            }
            teamMapper.insert(team);
        } else {
            if (team.getLogo() == null || team.getLogo().trim().isEmpty()) {
                team.setLogo("/images/teams/default.svg");
            }
            teamMapper.update(team);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // 先清理关联赛程和关注，避免外键约束报错
        matchMapper.deleteByTeamId(id);
        userFollowMapper.deleteByTarget("TEAM", id);
        teamMapper.deleteById(id);
    }
}
