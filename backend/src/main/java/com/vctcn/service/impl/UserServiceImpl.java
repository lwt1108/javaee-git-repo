package com.vctcn.service.impl;

import com.vctcn.entity.User;
import com.vctcn.mapper.FavoriteMapper;
import com.vctcn.mapper.NewsCommentMapper;
import com.vctcn.mapper.NotificationMapper;
import com.vctcn.mapper.UserFollowMapper;
import com.vctcn.mapper.UserMapper;
import com.vctcn.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private NewsCommentMapper newsCommentMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        return userMapper.findByUsernameAndPassword(username.trim(), password.trim());
    }

    @Override
    public User findById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        return userMapper.findByUsername(username.trim());
    }

    @Override
    public List<User> listAll() {
        return userMapper.listAll();
    }

    @Override
    @Transactional
    public void disable(Long id) {
        userMapper.updateStatus(id, 0);
    }

    @Override
    @Transactional
    public void enable(Long id) {
        userMapper.updateStatus(id, 1);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        userMapper.resetPassword(id, newPassword == null ? "123456" : newPassword);
    }

    @Override
    @Transactional
    public void register(String username, String password, String nickname) {
        User user = new User(username, password, nickname, 0, 1);
        user.setAvatar("/images/players/default.svg");
        userMapper.insert(user);
    }

    @Override
    @Transactional
    public void updateProfile(Long id, String nickname, String avatar) {
        String safeNickname = nickname == null || nickname.trim().isEmpty() ? "VCT观众" : nickname.trim();
        String safeAvatar = avatar == null || avatar.trim().isEmpty()
                ? "/images/players/default.svg" : avatar.trim();
        userMapper.updateProfile(id, safeNickname, safeAvatar);
    }

    @Override
    @Transactional
    public void deleteAccount(Long id) {
        if (id == null) return;
        userFollowMapper.deleteByUser(id);
        favoriteMapper.deleteByUser(id);
        newsCommentMapper.deleteByUser(id);
        notificationMapper.deleteByUser(id);
        userMapper.deleteById(id);
    }
}
