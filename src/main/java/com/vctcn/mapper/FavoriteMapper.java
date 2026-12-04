package com.vctcn.mapper;

import com.vctcn.entity.Favorite;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收藏夹数据访问接口：收藏与特别关心完全隔离
 */
public interface FavoriteMapper {

    List<Favorite> listByUser(@Param("userId") Long userId);

    Favorite find(@Param("userId") Long userId,
                  @Param("targetType") String targetType,
                  @Param("targetId") Long targetId);

    int insert(Favorite favorite);

    int delete(@Param("userId") Long userId,
               @Param("targetType") String targetType,
               @Param("targetId") Long targetId);

    /** 删除资讯或对象时清理收藏 */
    int deleteByTarget(@Param("targetType") String targetType,
                       @Param("targetId") Long targetId);

    /** 注销账号时清理该用户全部收藏 */
    int deleteByUser(@Param("userId") Long userId);
}
