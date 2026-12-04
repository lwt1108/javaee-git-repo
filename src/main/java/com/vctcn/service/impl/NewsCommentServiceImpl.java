package com.vctcn.service.impl;

import com.vctcn.entity.News;
import com.vctcn.entity.NewsComment;
import com.vctcn.mapper.NewsCommentMapper;
import com.vctcn.mapper.NewsMapper;
import com.vctcn.service.NotificationService;
import com.vctcn.service.NewsCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 评论审核业务实现：用户提交后由系统按规则自动审核，审核结果统一发送通知。
 * 管理员仍可在后台手动纠正审核结果，无需人工值守即可完成常规审核。
 */
@Service
public class NewsCommentServiceImpl implements NewsCommentService {

    /** 自动审核拦截词：命中即驳回 */
    private static final String[] BLOCK_WORDS = {
            "广告", "加群", "代练", "博彩", "刷单", "外挂", "垃圾", "辱骂", "傻逼", "私信我"
    };

    @Autowired
    private NewsCommentMapper newsCommentMapper;

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public List<NewsComment> listApprovedByNews(Long newsId) {
        return newsCommentMapper.listApprovedByNews(newsId);
    }

    @Override
    public List<NewsComment> listByStatus(String status, Long newsId) {
        return newsCommentMapper.listByStatus(status, newsId);
    }

    @Override
    public NewsComment findById(Long id) {
        return newsCommentMapper.findById(id);
    }

    /**
     * 用户提交评论：先落库，再立即由系统自动审核。
     * reviewer_id = 0 表示系统自动处理，不是管理员手动操作。
     */
    @Override
    @Transactional
    public void submit(Long newsId, Long userId, String content) {
        if (content == null || content.trim().isEmpty()) return;
        NewsComment comment = new NewsComment();
        comment.setNewsId(newsId);
        comment.setUserId(userId);
        comment.setContent(content.trim());
        newsCommentMapper.insert(comment);
        autoReview(comment);
    }

    /** 统一的审核结果通知：对用户只显示“评论审核通过/驳回” */
    private void notifyReviewResult(NewsComment comment, String target) {
        News news = newsMapper.findById(comment.getNewsId());
        String newsTitle = news == null ? "资讯" : news.getTitle();
        boolean approved = "APPROVED".equals(target);
        String title = approved ? "评论审核通过" : "评论审核驳回";
        String text = "您在《" + newsTitle + "》下的评论" + (approved ? "已通过审核，现对外可见。" : "未通过审核。");
        notificationService.create(comment.getUserId(), title, text, "/user/news/" + comment.getNewsId());
    }

    /** 单条评论的自动审核判定 */
    private String decideBySystem(String content) {
        String text = content == null ? "" : content.replaceAll("\\s", "");
        for (String word : BLOCK_WORDS) {
            if (text.contains(word)) {
                return "REJECTED";
            }
        }
        return text.length() < 6 ? "REJECTED" : "APPROVED";
    }

    /** 提交后自动审核：命中违规词或内容过短则驳回，其余通过 */
    private void autoReview(NewsComment comment) {
        String target = decideBySystem(comment.getContent());
        comment.setStatus(target);
        newsCommentMapper.updateStatus(comment.getId(), target, 0L);
        notifyReviewResult(comment, target);
    }

    @Override
    @Transactional
    public void review(Long id, String status, Long reviewerId) {
        NewsComment comment = newsCommentMapper.findById(id);
        if (comment == null) return;
        String target = "APPROVED".equals(status) ? "APPROVED" : "REJECTED";
        newsCommentMapper.updateStatus(id, target, reviewerId);

        // 状态未发生变化时不重复打扰用户；管理员纠正误操作时会重新通知
        if (target.equals(comment.getStatus())) {
            return;
        }
        notifyReviewResult(comment, target);
    }

    @Override
    @Transactional
    public void batchReview(List<Long> ids, String status, Long reviewerId) {
        if (ids == null || ids.isEmpty()) return;
        for (Long id : ids) {
            review(id, status, reviewerId);
        }
    }

    @Override
    public int countByStatus(String status) {
        return newsCommentMapper.countByStatus(status);
    }

    @Override
    public List<NewsComment> listByUser(Long userId) {
        return newsCommentMapper.listByUser(userId);
    }

    @Override
    @Transactional
    public void deleteMine(Long id, Long userId) {
        newsCommentMapper.deleteById(id, userId);
    }
}
