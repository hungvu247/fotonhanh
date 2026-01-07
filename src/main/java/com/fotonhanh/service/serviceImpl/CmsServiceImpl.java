package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.StaticPageType;
import com.fotonhanh.entity.BannerEntity;
import com.fotonhanh.entity.ContactInfoEntity;
import com.fotonhanh.entity.FaqEntity;
import com.fotonhanh.entity.StaticPageEntity;
import com.fotonhanh.model.cms.*;
import com.fotonhanh.repository.BannerRepository;
import com.fotonhanh.repository.ContactInfoRepository;
import com.fotonhanh.repository.FaqRepository;
import com.fotonhanh.repository.StaticPageRepository;
import com.fotonhanh.service.CmsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CmsServiceImpl implements CmsService {
    private final BannerRepository bannerRepository;
    private final FaqRepository faqRepository;
    private final StaticPageRepository staticPageRepository;
    private final ContactInfoRepository contactInfoRepository;

    // ======= BANNERS =======
    @Override
    public List<BannerDto> getActiveBanners() {
        Date now = new Date();
        List<BannerEntity> list = bannerRepository.findByActiveTrueAndStartAtBeforeAndEndAtAfterOrderByDisplayOrderAsc(now, now);
        if (list.isEmpty()) {
            list = bannerRepository.findByActiveTrueOrderByDisplayOrderAsc();
        }
        return list.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public List<BannerDto> getAllBanners() {
        return bannerRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public BannerDto createBanner(BannerDto dto) {
        BannerEntity e = fromDto(dto);
        e.setId(null);
        return toDto(bannerRepository.save(e));
    }

    @Override
    public BannerDto updateBanner(Long id, BannerDto dto) {
        BannerEntity e = bannerRepository.findById(id).orElseThrow(() -> new RuntimeException("Banner not found"));
        e.setTitle(dto.getTitle());
        e.setImageUrl(dto.getImageUrl());
        e.setLinkUrl(dto.getLinkUrl());
        e.setDisplayOrder(dto.getDisplayOrder());
        e.setActive(dto.getActive());
        e.setStartAt(dto.getStartAt());
        e.setEndAt(dto.getEndAt());
        return toDto(bannerRepository.save(e));
    }

    @Override
    public void deleteBanner(Long id) {
        bannerRepository.deleteById(id);
    }

    // ======= FAQ =======
    @Override
    public List<FaqDto> getPublicFaqs() {
        return faqRepository.findByActiveTrueOrderByDisplayOrderAsc().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public List<FaqDto> getAllFaqs() {
        return faqRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public FaqDto createFaq(FaqDto dto) {
        FaqEntity e = fromDto(dto);
        e.setId(null);
        return toDto(faqRepository.save(e));
    }

    @Override
    public FaqDto updateFaq(Long id, FaqDto dto) {
        FaqEntity e = faqRepository.findById(id).orElseThrow(() -> new RuntimeException("FAQ not found"));
        e.setQuestion(dto.getQuestion());
        e.setAnswer(dto.getAnswer());
        e.setActive(dto.getActive());
        e.setDisplayOrder(dto.getDisplayOrder());
        return toDto(faqRepository.save(e));
    }

    @Override
    public void deleteFaq(Long id) {
        faqRepository.deleteById(id);
    }

    // ======= STATIC PAGES =======
    @Override
    public StaticPageDto getPage(StaticPageType type) {
        StaticPageEntity e = staticPageRepository.findByType(type).orElse(null);
        if (e == null) return null;
        return StaticPageDto.builder().type(e.getType()).title(e.getTitle()).content(e.getContent()).build();
    }

    @Override
    public StaticPageDto upsertPage(StaticPageDto dto) {
        StaticPageEntity e = staticPageRepository.findByType(dto.getType()).orElse(
                StaticPageEntity.builder().type(dto.getType()).build()
        );
        e.setTitle(dto.getTitle());
        e.setContent(dto.getContent());
        e = staticPageRepository.save(e);
        return StaticPageDto.builder().type(e.getType()).title(e.getTitle()).content(e.getContent()).build();
    }

    // ======= CONTACT =======
    @Override
    public ContactInfoDto getContact() {
        ContactInfoEntity e = contactInfoRepository.findAll().stream().findFirst().orElse(null);
        if (e == null) return null;
        return toDto(e);
    }

    @Override
    public ContactInfoDto updateContact(ContactInfoDto dto) {
        ContactInfoEntity e = contactInfoRepository.findAll().stream().findFirst().orElse(new ContactInfoEntity());
        e.setEmail(dto.getEmail());
        e.setPhone(dto.getPhone());
        e.setAddress(dto.getAddress());
        e.setFacebook(dto.getFacebook());
        e.setZalo(dto.getZalo());
        e.setWebsite(dto.getWebsite());
        e = contactInfoRepository.save(e);
        return toDto(e);
    }

    // ======= MAPPERS =======
    private BannerDto toDto(BannerEntity e) {
        if (e == null) return null;
        return BannerDto.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .imageUrl(e.getImageUrl())
                .linkUrl(e.getLinkUrl())
                .displayOrder(e.getDisplayOrder())
                .active(e.getActive())
                .startAt(e.getStartAt())
                .endAt(e.getEndAt())
                .build();
    }

    private BannerEntity fromDto(BannerDto dto) {
        if (dto == null) return null;
        return BannerEntity.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .imageUrl(dto.getImageUrl())
                .linkUrl(dto.getLinkUrl())
                .displayOrder(dto.getDisplayOrder())
                .active(dto.getActive())
                .startAt(dto.getStartAt())
                .endAt(dto.getEndAt())
                .build();
    }

    private FaqDto toDto(FaqEntity e) {
        if (e == null) return null;
        return FaqDto.builder()
                .id(e.getId())
                .question(e.getQuestion())
                .answer(e.getAnswer())
                .active(e.getActive())
                .displayOrder(e.getDisplayOrder())
                .build();
    }

    private FaqEntity fromDto(FaqDto dto) {
        if (dto == null) return null;
        return FaqEntity.builder()
                .id(dto.getId())
                .question(dto.getQuestion())
                .answer(dto.getAnswer())
                .active(dto.getActive())
                .displayOrder(dto.getDisplayOrder())
                .build();
    }

    private ContactInfoDto toDto(ContactInfoEntity e) {
        if (e == null) return null;
        return ContactInfoDto.builder()
                .email(e.getEmail())
                .phone(e.getPhone())
                .address(e.getAddress())
                .facebook(e.getFacebook())
                .zalo(e.getZalo())
                .website(e.getWebsite())
                .build();
    }
}
