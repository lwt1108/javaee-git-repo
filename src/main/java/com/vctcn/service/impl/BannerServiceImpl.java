package com.vctcn.service.impl;

import com.vctcn.entity.Banner;
import com.vctcn.mapper.BannerMapper;
import com.vctcn.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 轮播海报业务实现
 */
@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerMapper bannerMapper;

    @Override
    public List<Banner> listActive() {
        return bannerMapper.listActive();
    }

    @Override
    public List<Banner> listAll() {
        return bannerMapper.listAll();
    }

    @Override
    public Banner findById(Long id) {
        return bannerMapper.findById(id);
    }

    @Override
    @Transactional
    public void save(Banner banner) {
        if (banner.getImagePath() == null || banner.getImagePath().trim().isEmpty()) {
            banner.setImagePath("/images/banners/default.svg");
        }
        if (banner.getSortOrder() == null) {
            banner.setSortOrder(0);
        }
        if (banner.getStatus() == null) {
            banner.setStatus(1);
        }
        if (banner.getId() == null) {
            bannerMapper.insert(banner);
        } else {
            bannerMapper.update(banner);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        bannerMapper.deleteById(id);
    }
}
