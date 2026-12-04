package com.vctcn.mapper;

import com.vctcn.entity.News;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资讯数据访问接口（新增模块，未改动选手战绩相关 Mapper）
 */
public interface NewsMapper {

    /** 全量资讯，按发布时间倒序 */
    List<News> listAll();

    News findById(@Param("id") Long id);

    /** 浏览量 +1，用于资讯浏览量统计 */
    int increaseView(@Param("id") Long id);

    /** 管理员资讯管理：新增 / 编辑 / 删除 */
    int insert(News news);

    int update(News news);

    int deleteById(@Param("id") Long id);
}
