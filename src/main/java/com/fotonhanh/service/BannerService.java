package com.fotonhanh.service;

import com.fotonhanh.entity.BannerEntity;

import java.util.List;

public interface BannerService {
    List<BannerEntity> listBanners(String placement, String status);
    BannerEntity createBanner(BannerEntity payload);
    BannerEntity updateBanner(Long id, BannerEntity payload);
    boolean deleteBanner(Long id);
}

