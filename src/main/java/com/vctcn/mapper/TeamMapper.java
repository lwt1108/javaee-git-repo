package com.vctcn.mapper;

import com.vctcn.entity.Team;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * VCT CN 战队数据访问接口
 */
public interface TeamMapper {

    List<Team> listAll();

    Team findById(@Param("id") Long id);

    int insert(Team team);

    int update(Team team);

    int deleteById(@Param("id") Long id);

    /** 统计战队下的选手数量 */
    int countPlayers(@Param("id") Long id);
}
