package com.vctcn.service;

import com.vctcn.entity.Team;

import java.util.List;

/**
 * 战队业务接口
 */
public interface TeamService {

    List<Team> listAll();

    Team findById(Long id);

    /** 新增或更新，id 为空表示新增 */
    void save(Team team);

    /** 删除战队时同步清理关联赛程、关注记录 */
    void delete(Long id);
}
