package com.vctcn.mapper;

import com.vctcn.entity.NewsComment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论与审核数据访问接口
 */
public interface NewsCommentMapper {

    /** 前台只读取审核通过的评论 */
    List<NewsComment> listApprovedByNews(@Param("newsId") Long newsId);

    /** 后台按状态 + 资讯读取评论，条件为空表示全部 */
    List<NewsComment> listByStatus(@Param("status") String status,
                                   @Param("newsId") Long newsId);

    NewsComment findById(@Param("id") Long id);

    int insert(NewsComment comment);

    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("reviewerId") Long reviewerId);

    int countByStatus(@Param("status") String status);

    /** 个人主页：查看当前用户发出的全部评论（含未审核与驳回） */
    List<NewsComment> listByUser(@Param("userId") Long userId);

    /** 用户只能删除自己的评论 */
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);

    /** 删除资讯时清理其评论 */
    int deleteByNews(@Param("newsId") Long newsId);

    /** 批量审核 */
    int updateStatusByIds(@Param("ids") List<Long> ids,
                          @Param("status") String status,
                          @Param("reviewerId") Long reviewerId);

    /** 注销账号时清理该用户全部评论 */
    int deleteByUser(@Param("userId") Long userId);
}
