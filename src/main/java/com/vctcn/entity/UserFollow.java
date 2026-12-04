package com.vctcn.entity;

/**
 * 用户特别关心实体，对应数据表 user_follow
 * targetType：TEAM（战队）或 PLAYER（选手）
 */
public class UserFollow {

    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private java.util.Date createTime;

    public UserFollow() {
    }

    public UserFollow(Long userId, String targetType, Long targetId) {
        this.userId = userId;
        this.targetType = targetType;
        this.targetId = targetId;
    }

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
