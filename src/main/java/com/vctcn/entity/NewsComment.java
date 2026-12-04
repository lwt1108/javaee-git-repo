package com.vctcn.entity;

/**
 * 资讯评论实体，对应数据表 news_comment。
 * 三种状态：PENDING 待审核 / APPROVED 已通过 / REJECTED 已驳回。
 */
public class NewsComment {

    private Long id;
    private Long newsId;
    private Long userId;
    private String content;
    private String status;
    private java.util.Date reviewTime;
    private Long reviewerId;
    private java.util.Date createTime;

    /** 联表展示用：资讯标题 */
    private String newsTitle;
    /** 联表展示用：评论用户账号 */
    private String username;
    /** 联表展示用：评论用户昵称 */
    private String nickname;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNewsId() {
        return newsId;
    }

    public void setNewsId(Long newsId) {
        this.newsId = newsId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public java.util.Date getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(java.util.Date reviewTime) {
        this.reviewTime = reviewTime;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }

    public String getNewsTitle() {
        return newsTitle;
    }

    public void setNewsTitle(String newsTitle) {
        this.newsTitle = newsTitle;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /** 页面展示用中文状态 */
    public String getStatusText() {
        if ("APPROVED".equals(status)) return "已通过";
        if ("REJECTED".equals(status)) return "已驳回";
        return "待审核";
    }
}
