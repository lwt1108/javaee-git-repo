package com.vctcn.service;

import com.vctcn.entity.NewsComment;

import java.util.List;

/**
 * 评论审核业务接口：提交后为 PENDING，仅 APPROVED 对外可见
 */
public interface NewsCommentService {

    List<NewsComment> listApprovedByNews(Long newsId);

    List<NewsComment> listByStatus(String status, Long newsId);

    NewsComment findById(Long id);

    void submit(Long newsId, Long userId, String content);

    /** 审核：status 为 APPROVED 或 REJECTED */
    void review(Long id, String status, Long reviewerId);

    int countByStatus(String status);

    /** 个人主页：我发出的评论 */
    List<NewsComment> listByUser(Long userId);

    /** 个人主页：删除自己的评论 */
    void deleteMine(Long id, Long userId);

    /** 管理员批量审核 */
    void batchReview(List<Long> ids, String status, Long reviewerId);
}
