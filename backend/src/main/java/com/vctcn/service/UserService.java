package com.vctcn.service;

import com.vctcn.entity.User;

import java.util.List;

/**
 * 用户业务接口
 */
public interface UserService {

    /** 登录校验，禁用账号返回 null */
    User login(String username, String password);

    User findById(Long id);

    /** 按账号查询，注册时用于判断是否重名 */
    User findByUsername(String username);

    List<User> listAll();

    /** 禁用账号 */
    void disable(Long id);

    /** 启用账号 */
    void enable(Long id);

    /** 重置密码为指定值 */
    void resetPassword(Long id, String newPassword);

    /** 普通用户自助注册，注册后角色为普通用户且状态启用 */
    void register(String username, String password, String nickname);

    /** 个人主页：只修改昵称和头像，不能改角色和状态 */
    void updateProfile(Long id, String nickname, String avatar);

    /** 个人主页：注销账号并清理其关注、收藏、评论和通知 */
    void deleteAccount(Long id);
}
