package com.vctcn.service.impl;

import com.vctcn.entity.UserFollow;
import com.vctcn.mapper.UserFollowMapper;
import com.vctcn.service.UserFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 特别关心业务实现
 */
@Service
public class UserFollowServiceImpl implements UserFollowService {

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Override
    public List<UserFollow> listByUserId(Long userId) {
        return userFollowMapper.listByUserId(userId);
    }

    @Override
    public boolean isFollowed(Long userId, String targetType, Long targetId) {
        if (userId == null || targetId == null) {
            return false;
        }
        return userFollowMapper.find(userId, targetType, targetId) != null;
    }

    @Override
    @Transactional
    public void follow(Long userId, String targetType, Long targetId) {
        if (isFollowed(userId, targetType, targetId)) {
            return;
        }
        userFollowMapper.insert(new UserFollow(userId, targetType, targetId));
    }

    @Override
    @Transactional
    public void unfollow(Long userId, String targetType, Long targetId) {
        userFollowMapper.delete(userId, targetType, targetId);
    }
}
