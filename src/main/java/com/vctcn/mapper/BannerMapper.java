package com.vctcn.mapper;

import com.vctcn.entity.Banner;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 轮播海报数据访问接口
 */
public interface BannerMapper {

    /** 用户大厅只读取启用的海报，按 sort_order 升序 */
    List<Banner> listActive();

    List<Banner> listAll();

    Banner findById(@Param("id") Long id);

    int insert(Banner banner);

    int update(Banner banner);

    int deleteById(@Param("id") Long id);
}
