package com.vctcn.service;

import com.vctcn.entity.Banner;

import java.util.List;

/**
 * 轮播海报业务接口
 */
public interface BannerService {

    List<Banner> listActive();

    List<Banner> listAll();

    Banner findById(Long id);

    void save(Banner banner);

    void delete(Long id);
}
