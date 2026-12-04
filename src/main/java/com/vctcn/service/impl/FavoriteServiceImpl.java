package com.vctcn.service.impl;

import com.vctcn.entity.Favorite;
import com.vctcn.mapper.FavoriteMapper;
import com.vctcn.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 收藏夹业务实现：收藏不会写入 user_follow，也不会影响资讯/赛程优先排序。
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    private String normalize(String targetType) {
        return targetType == null ? "" : targetType.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    public List<Favorite> listByUser(Long userId) {
        return favoriteMapper.listByUser(userId);
    }

    @Override
    public boolean isFavorited(Long userId, String targetType, Long targetId) {
        return favoriteMapper.find(userId, normalize(targetType), targetId) != null;
    }

    @Override
    @Transactional
    public void add(Long userId, String targetType, Long targetId) {
        String type = normalize(targetType);
        if (!"NEWS".equals(type) && !"TEAM".equals(type) && !"PLAYER".equals(type)) {
            return;
        }
        if (isFavorited(userId, type, targetId)) {
            return;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTargetType(type);
        favorite.setTargetId(targetId);
        favoriteMapper.insert(favorite);
    }

    @Override
    @Transactional
    public void remove(Long userId, String targetType, Long targetId) {
        favoriteMapper.delete(userId, normalize(targetType), targetId);
    }

    @Override
    public Set<String> favoriteKeys(Long userId) {
        Set<String> keys = new HashSet<>();
        if (userId == null) return keys;
        for (Favorite favorite : favoriteMapper.listByUser(userId)) {
            keys.add(favorite.getTargetType() + ":" + favorite.getTargetId());
        }
        return keys;
    }
}
