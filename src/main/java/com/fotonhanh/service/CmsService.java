package com.fotonhanh.service;

import com.fotonhanh.constant.StaticPageType;
import com.fotonhanh.model.cms.*;

import java.util.List;

public interface CmsService {
    // Banner
    List<BannerDto> getActiveBanners();
    List<BannerDto> getAllBanners();
    BannerDto createBanner(BannerDto dto);
    BannerDto updateBanner(Long id, BannerDto dto);
    void deleteBanner(Long id);

    // FAQ
    List<FaqDto> getPublicFaqs();
    List<FaqDto> getAllFaqs();
    FaqDto createFaq(FaqDto dto);
    FaqDto updateFaq(Long id, FaqDto dto);
    void deleteFaq(Long id);

    // Static Pages
    StaticPageDto getPage(StaticPageType type);
    StaticPageDto upsertPage(StaticPageDto dto);

    // Contact Info
    ContactInfoDto getContact();
    ContactInfoDto updateContact(ContactInfoDto dto);
}

