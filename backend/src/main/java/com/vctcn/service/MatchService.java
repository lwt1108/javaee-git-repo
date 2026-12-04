package com.vctcn.service;

import com.vctcn.entity.MatchEntity;

import java.util.List;

/**
 * 赛程业务接口
 */
public interface MatchService {

    List<MatchEntity> listAll();

    MatchEntity findById(Long id);

    void save(MatchEntity matchEntity);

    void delete(Long id);

    /**
     * 用户大厅赛程：本人特别关心的战队/选手相关比赛优先展示，
     * 其余比赛按开赛时间升序排列。
     */
    List<MatchEntity> listPriorityForUser(Long userId);
}
