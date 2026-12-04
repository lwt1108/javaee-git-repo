package com.vctcn.service;

import com.vctcn.entity.Favorite;

import java.util.List;
import java.util.Set;

/**
 * 收藏夹业务接口：与特别关心完全分离，只用于收藏夹展示
 */
public interface FavoriteService {

    List<Favorite> listByUser(Long userId);

    boolean isFavorited(Long userId, String targetType, Long targetId);

    void add(Long userId, String targetType, Long targetId);

    void remove(Long userId, String targetType, Long targetId);

    /** 生成 "TYPE:ID" 形式的键，供页面快速判断收藏状态 */
    Set<String> favoriteKeys(Long userId);
}
