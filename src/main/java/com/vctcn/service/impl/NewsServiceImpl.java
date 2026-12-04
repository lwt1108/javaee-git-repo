package com.vctcn.service.impl;

import com.vctcn.entity.News;
import com.vctcn.entity.Player;
import com.vctcn.entity.UserFollow;
import com.vctcn.mapper.FavoriteMapper;
import com.vctcn.mapper.NewsCommentMapper;
import com.vctcn.mapper.NewsMapper;
import com.vctcn.service.NewsService;
import com.vctcn.service.PlayerService;
import com.vctcn.service.UserFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 资讯业务实现。
 * 排序依据只来自 user_follow（特别关心），收藏 favorite 不参与排序。
 */
@Service
public class NewsServiceImpl implements NewsService {

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private UserFollowService userFollowService;

    @Autowired
    private PlayerService playerService;

    @Autowired
    private NewsCommentMapper newsCommentMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    public List<News> listAll() {
        return newsMapper.listAll();
    }

    /** 收集用户特别关心的战队 ID（选手关注换算为其所属战队） */
    private Set<Long> focusTeamIds(Long userId) {
        Set<Long> focusTeamIds = new HashSet<>();
        if (userId == null) return focusTeamIds;
        for (UserFollow follow : userFollowService.listByUserId(userId)) {
            if ("TEAM".equals(follow.getTargetType())) {
                focusTeamIds.add(follow.getTargetId());
            } else if ("PLAYER".equals(follow.getTargetType())) {
                Player player = playerService.findById(follow.getTargetId());
                if (player != null && player.getTeamId() != null) {
                    focusTeamIds.add(player.getTeamId());
                }
            }
        }
        return focusTeamIds;
    }

    @Override
    public List<News> listPriorityForUser(Long userId) {
        final Set<Long> focusTeamIds = focusTeamIds(userId);
        List<News> result = new ArrayList<>(newsMapper.listAll());
        result.sort(Comparator
                .comparingInt((News n) -> isFocus(n, focusTeamIds) ? 0 : 1)
                .thenComparing(News::getPublishTime, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    /** 判断资讯是否关联当前用户的特别关心对象 */
    private boolean isFocus(News news, Set<Long> focusTeamIds) {
        return (news.getTeamId() != null && focusTeamIds.contains(news.getTeamId()))
                || (news.getPlayerId() != null && focusTeamIds.contains(news.getPlayerId()));
    }

    @Override
    public Set<Long> focusNewsIds(Long userId) {
        Set<Long> focusTeamIds = focusTeamIds(userId);
        Set<Long> newsIds = new HashSet<>();
        for (News news : newsMapper.listAll()) {
            if (isFocus(news, focusTeamIds)) {
                newsIds.add(news.getId());
            }
        }
        return newsIds;
    }

    @Override
    public List<News> listHot(int limit) {
        List<News> result = new ArrayList<>(newsMapper.listAll());
        result.sort(Comparator.comparing(News::getViewCount, Comparator.nullsLast(Comparator.reverseOrder())));
        if (limit > 0 && result.size() > limit) {
            return result.subList(0, limit);
        }
        return result;
    }

    @Override
    public News findById(Long id) {
        return newsMapper.findById(id);
    }

    @Override
    public News findByIdAndIncreaseView(Long id) {
        newsMapper.increaseView(id);
        return newsMapper.findById(id);
    }

    @Override
    @Transactional
    public void save(News news) {
        if (news.getId() == null) {
            newsMapper.insert(news);
        } else {
            newsMapper.update(news);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        newsCommentMapper.deleteByNews(id);
        favoriteMapper.deleteByTarget("NEWS", id);
        newsMapper.deleteById(id);
    }
}
