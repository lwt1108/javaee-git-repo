package com.vctcn.mapper;

import com.vctcn.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户数据访问接口
 */
public interface UserMapper {

    /** 登录校验 */
    User findByUsernameAndPassword(@Param("username") String username,
                                   @Param("password") String password);

    /** 按账号查询（登录时判断账号是否存在、是否禁用） */
    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    List<User> listAll();

    int insert(User user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int resetPassword(@Param("id") Long id, @Param("password") String password);

    int update(User user);

    /** 用户自助修改昵称与头像，不触碰角色和状态 */
    int updateProfile(@Param("id") Long id,
                      @Param("nickname") String nickname,
                      @Param("avatar") String avatar);

    int deleteById(@Param("id") Long id);
}
