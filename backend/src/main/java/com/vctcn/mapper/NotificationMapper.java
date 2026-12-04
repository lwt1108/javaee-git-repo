package com.vctcn.mapper;

import com.vctcn.entity.Notification;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息通知数据访问接口
 */
public interface NotificationMapper {

    List<Notification> listByUser(@Param("userId") Long userId);

    int countUnread(@Param("userId") Long userId);

    Notification findById(@Param("id") Long id);

    int insert(Notification notification);

    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    int markAllRead(@Param("userId") Long userId);

    /** 注销账号时清理该用户全部通知 */
    int deleteByUser(@Param("userId") Long userId);
}
