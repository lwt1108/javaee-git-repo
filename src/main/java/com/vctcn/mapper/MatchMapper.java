package com.vctcn.mapper;

import com.vctcn.entity.MatchEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * VCT CN 国内联赛赛程数据访问接口
 */
public interface MatchMapper {

    /** 联表查询，带出双方战队名称与 logo */
    List<MatchEntity> listAll();

    MatchEntity findById(@Param("id") Long id);

    int insert(MatchEntity matchEntity);

    int update(MatchEntity matchEntity);

    int deleteById(@Param("id") Long id);

    /** 删除战队前清理涉及该战队的赛程 */
    int deleteByTeamId(@Param("teamId") Long teamId);
}
