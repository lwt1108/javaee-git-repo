package com.vctcn.entity;

/**
 * 收藏实体，对应数据表 favorite。
 * 收藏与特别关心是两套独立机制：收藏只进入收藏夹，不参与首页排序。
 */
public class Favorite {

    private Long id;
    private Long userId;
    /** NEWS / TEAM / PLAYER */
    private String targetType;
    private Long targetId;
    private java.util.Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }
}
