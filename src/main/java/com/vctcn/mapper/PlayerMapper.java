package com.vctcn.mapper;

import com.vctcn.entity.Player;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * VCT CN 选手数据访问接口
 */
public interface PlayerMapper {

    /** 联表查询，带出所属战队名称 */
    List<Player> listAll();

    Player findById(@Param("id") Long id);

    List<Player> listByTeamId(@Param("teamId") Long teamId);

    int insert(Player player);

    int update(Player player);

    int deleteById(@Param("id") Long id);
}
