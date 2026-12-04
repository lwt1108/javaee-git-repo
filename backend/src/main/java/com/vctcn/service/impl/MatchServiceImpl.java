package com.vctcn.service.impl;

import com.vctcn.entity.MatchEntity;
import com.vctcn.entity.Player;
import com.vctcn.entity.UserFollow;
import com.vctcn.mapper.MatchMapper;
import com.vctcn.mapper.PlayerMapper;
import com.vctcn.mapper.UserFollowMapper;
import com.vctcn.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 赛程业务实现
 */
@Service
public class MatchServiceImpl implements MatchService {

    @Autowired
    private MatchMapper matchMapper;

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Autowired
    private PlayerMapper playerMapper;

    @Override
    public List<MatchEntity> listAll() {
        return matchMapper.listAll();
    }

    @Override
    public MatchEntity findById(Long id) {
        return matchMapper.findById(id);
    }

    @Override
    @Transactional
    public void save(MatchEntity matchEntity) {
        if (matchEntity.getId() == null) {
            matchMapper.insert(matchEntity);
        } else {
            matchMapper.update(matchEntity);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        matchMapper.deleteById(id);
    }

    @Override
    public List<MatchEntity> listPriorityForUser(Long userId) {
        List<MatchEntity> matches = matchMapper.listAll();
        if (userId == null) {
            return matches;
        }

        // 收集特别关联的战队：直接关注的战队 + 关注的选手所属战队
        Set<Long> focusTeamIds = new HashSet<>();
        List<UserFollow> follows = userFollowMapper.listByUserId(userId);
        for (UserFollow follow : follows) {
            if ("TEAM".equals(follow.getTargetType())) {
                focusTeamIds.add(follow.getTargetId());
            } else if ("PLAYER".equals(follow.getTargetType())) {
                Player player = playerMapper.findById(follow.getTargetId());
                if (player != null && player.getTeamId() != null) {
                    focusTeamIds.add(player.getTeamId());
                }
            }
        }

        final Set<Long> focus = focusTeamIds;
        matches.sort(new Comparator<MatchEntity>() {
            @Override
            public int compare(MatchEntity a, MatchEntity b) {
                boolean aFocus = focus.contains(a.getTeamAId()) || focus.contains(a.getTeamBId());
                boolean bFocus = focus.contains(b.getTeamAId()) || focus.contains(b.getTeamBId());
                if (aFocus != bFocus) {
                    return aFocus ? -1 : 1;
                }
                if (a.getMatchTime() == null) {
                    return 1;
                }
                if (b.getMatchTime() == null) {
                    return -1;
                }
                return a.getMatchTime().compareTo(b.getMatchTime());
            }
        });
        return matches;
    }
}
