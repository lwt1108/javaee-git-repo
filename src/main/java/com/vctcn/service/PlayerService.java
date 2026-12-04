package com.vctcn.service;

import com.vctcn.entity.Player;

import java.util.List;

/**
 * 选手业务接口
 */
public interface PlayerService {

    List<Player> listAll();

    List<Player> listByTeamId(Long teamId);

    Player findById(Long id);

    void save(Player player);

    /** 删除选手时同步清理关注记录 */
    void delete(Long id);
}
