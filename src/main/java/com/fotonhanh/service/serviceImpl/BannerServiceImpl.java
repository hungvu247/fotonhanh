package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.BannerEntity;
import com.fotonhanh.repository.BannerRepository;
import com.fotonhanh.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BannerServiceImpl implements BannerService {

    private final BannerRepository bannerRepository;

    @Override
    public List<BannerEntity> listBanners(String placement, String status) {
        if (placement != null && !placement.isBlank() && status != null && !status.isBlank()) {
            return bannerRepository.findActiveByPlacement(placement, status, null);
        } else if (placement != null && !placement.isBlank()) {
            return bannerRepository.findByPlacementIgnoreCaseOrderByDisplayOrderAsc(placement);
        } else if (status != null && !status.isBlank()) {
            return bannerRepository.findByStatusIgnoreCaseOrderByDisplayOrderAsc(status);
        }
        return bannerRepository.findAll();
    }

    @Override
    public BannerEntity createBanner(BannerEntity payload) {
        return bannerRepository.save(payload);
    }

    @Override
    public BannerEntity updateBanner(Long id, BannerEntity payload) {
        BannerEntity existing = bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy banner"));

        if (payload.getTitle() != null) existing.setTitle(payload.getTitle());
        if (payload.getPlacement() != null) existing.setPlacement(payload.getPlacement());
        if (payload.getStatus() != null) existing.setStatus(payload.getStatus());
        if (payload.getDescription() != null) existing.setDescription(payload.getDescription());
        if (payload.getImageUrl() != null) existing.setImageUrl(payload.getImageUrl());
        if (payload.getLinkUrl() != null) existing.setLinkUrl(payload.getLinkUrl());
        if (payload.getDisplayOrder() != null) existing.setDisplayOrder(payload.getDisplayOrder());
        if (payload.getActive() != null) existing.setActive(payload.getActive());
        if (payload.getStartAt() != null) existing.setStartAt(payload.getStartAt());
        if (payload.getEndAt() != null) existing.setEndAt(payload.getEndAt());

        return bannerRepository.save(existing);
    }

    @Override
    public boolean deleteBanner(Long id) {
        if (!bannerRepository.existsById(id)) {
            return false;
        }
        bannerRepository.deleteById(id);
        return true;
    }
}
