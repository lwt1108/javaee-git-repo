package com.vctcn.service.impl;

import com.vctcn.entity.Notification;
import com.vctcn.mapper.NotificationMapper;
import com.vctcn.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 消息通知业务实现
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public List<Notification> listByUser(Long userId) {
        return notificationMapper.listByUser(userId);
    }

    @Override
    public int countUnread(Long userId) {
        return userId == null ? 0 : notificationMapper.countUnread(userId);
    }

    @Override
    @Transactional
    public void create(Long userId, String title, String content, String linkUrl) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setLinkUrl(linkUrl);
        notificationMapper.insert(notification);
    }

    @Override
    @Transactional
    public void markRead(Long id, Long userId) {
        notificationMapper.markRead(id, userId);
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        notificationMapper.markAllRead(userId);
    }
}
