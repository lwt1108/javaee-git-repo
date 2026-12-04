package com.vctcn.service;

import com.vctcn.entity.Notification;

import java.util.List;

/**
 * 消息通知业务接口
 */
public interface NotificationService {

    List<Notification> listByUser(Long userId);

    int countUnread(Long userId);

    void create(Long userId, String title, String content, String linkUrl);

    void markRead(Long id, Long userId);

    void markAllRead(Long userId);
}
