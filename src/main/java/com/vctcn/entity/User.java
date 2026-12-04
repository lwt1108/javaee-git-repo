package com.vctcn.entity;

import java.util.Date;

/**
 * 系统用户实体，对应数据表 user
 * role = 1 管理员；role = 0 普通用户
 * status = 1 启用；status = 0 禁用
 */
public class User {

    private Long id;
    private String username;
    private String password;
    private String nickname;
    /** 用户头像路径：支持默认头像与真实图片头像 */
    private String avatar;
    private Integer role;
    private Integer status;
    private Date createTime;

    public User() {
    }

    public User(String username, String password, String nickname, Integer role, Integer status) {
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.role = role;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 页面展示用：角色中文名
     */
    public String getRoleText() {
        if (role != null && role == 1) {
            return "管理员";
        }
        return "普通用户";
    }

    /**
     * 页面展示用：状态中文名
     */
    public String getStatusText() {
        if (status != null && status == 1) {
            return "启用";
        }
        return "禁用";
    }
}
