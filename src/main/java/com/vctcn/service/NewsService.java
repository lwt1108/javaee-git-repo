package com.vctcn.service;

import com.vctcn.entity.News;

import java.util.List;
import java.util.Set;

/**
 * 资讯业务接口：特别关心的战队/选手相关资讯优先展示
 */
public interface NewsService {

    List<News> listAll();

    /** 用户视角：根据特别关心（不是收藏）排序 */
    List<News> listPriorityForUser(Long userId);

    News findById(Long id);

    /** 查看详情时浏览量 +1 */
    News findByIdAndIncreaseView(Long id);

    /** 当前用户特别关心对象对应的资讯 ID 集合，供页面打标 */
    Set<Long> focusNewsIds(Long userId);

    /** 按浏览量取热门资讯，用于首页轮播 */
    List<News> listHot(int limit);

    /** 管理员资讯管理 */
    void save(News news);

    void delete(Long id);
}
