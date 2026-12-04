package com.vctcn.service;

import com.vctcn.entity.UserFollow;

import java.util.List;

/**
 * 特别关心业务接口
 */
public interface UserFollowService {

    List<UserFollow> listByUserId(Long userId);

    boolean isFollowed(Long userId, String targetType, Long targetId);

    void follow(Long userId, String targetType, Long targetId);

    void unfollow(Long userId, String targetType, Long targetId);
}
