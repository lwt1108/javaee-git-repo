package com.vctcn.mapper;

import com.vctcn.entity.UserFollow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 特别关心数据访问接口
 */
public interface UserFollowMapper {

    List<UserFollow> listByUserId(@Param("userId") Long userId);

    UserFollow find(@Param("userId") Long userId,
                    @Param("targetType") String targetType,
                    @Param("targetId") Long targetId);

    int insert(UserFollow follow);

    int delete(@Param("userId") Long userId,
               @Param("targetType") String targetType,
               @Param("targetId") Long targetId);

    /** 删除某个对象上的全部关注（删除战队/选手时清理） */
    int deleteByTarget(@Param("targetType") String targetType,
                       @Param("targetId") Long targetId);

    /** 注销账号时清理该用户全部特别关心 */
    int deleteByUser(@Param("userId") Long userId);
}
