package com.vctcn.service.impl;

import com.vctcn.entity.Player;
import com.vctcn.mapper.PlayerMapper;
import com.vctcn.mapper.UserFollowMapper;
import com.vctcn.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 选手业务实现
 */
@Service
public class PlayerServiceImpl implements PlayerService {

    @Autowired
    private PlayerMapper playerMapper;

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Override
    public List<Player> listAll() {
        return playerMapper.listAll();
    }

    @Override
    public List<Player> listByTeamId(Long teamId) {
        return playerMapper.listByTeamId(teamId);
    }

    @Override
    public Player findById(Long id) {
        return playerMapper.findById(id);
    }

    @Override
    @Transactional
    public void save(Player player) {
        if (player.getAvatar() == null || player.getAvatar().trim().isEmpty()) {
            player.setAvatar("/images/players/default.svg");
        }
        // teamId 为空表示自由选手，允许保存
        if (player.getId() == null) {
            playerMapper.insert(player);
        } else {
            playerMapper.update(player);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        userFollowMapper.deleteByTarget("PLAYER", id);
        playerMapper.deleteById(id);
    }
}
