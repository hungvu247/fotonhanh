package com.fotonhanh.controller;

import com.fotonhanh.constant.StaticPageType;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.cms.BannerDto;
import com.fotonhanh.model.cms.ContactInfoDto;
import com.fotonhanh.model.cms.FaqDto;
import com.fotonhanh.model.cms.StaticPageDto;
import com.fotonhanh.service.CmsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cms")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CmsController {
    private final CmsService cmsService;

    // ======= PUBLIC =======
    @GetMapping("/banners")
    public ResultInfo<?> getBanners() {
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(cmsService.getActiveBanners()).build();
    }

    @GetMapping("/faqs")
    public ResultInfo<?> getFaqs() {
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(cmsService.getPublicFaqs()).build();
    }

    @GetMapping("/page/{type}")
    public ResultInfo<?> getPage(@PathVariable StaticPageType type) {
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(cmsService.getPage(type)).build();
    }

    @GetMapping("/contact")
    public ResultInfo<?> getContact() {
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(cmsService.getContact()).build();
    }

    // ======= ADMIN =======
    @GetMapping("/admin/banners")
    @PreAuthorize("hasRole('ADMIN')")
    public ResultInfo<?> getAllBanners() {
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(cmsService.getAllBanners()).build();
    }

    @PostMapping("/admin/banners")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createBanner(@RequestBody BannerDto dto) {
        return ResponseEntity.ok(cmsService.createBanner(dto));
    }

    @PutMapping("/admin/banners/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateBanner(@PathVariable Long id, @RequestBody BannerDto dto) {
        return ResponseEntity.ok(cmsService.updateBanner(id, dto));
    }

    @DeleteMapping("/admin/banners/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteBanner(@PathVariable Long id) {
        cmsService.deleteBanner(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/admin/faqs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResultInfo<?> getAllFaqs() {
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(cmsService.getAllFaqs()).build();
    }

    @PostMapping("/admin/faqs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createFaq(@RequestBody FaqDto dto) {
        return ResponseEntity.ok(cmsService.createFaq(dto));
    }

    @PutMapping("/admin/faqs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateFaq(@PathVariable Long id, @RequestBody FaqDto dto) {
        return ResponseEntity.ok(cmsService.updateFaq(id, dto));
    }

    @DeleteMapping("/admin/faqs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFaq(@PathVariable Long id) {
        cmsService.deleteFaq(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/admin/page")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> upsertPage(@RequestBody StaticPageDto dto) {
        return ResponseEntity.ok(cmsService.upsertPage(dto));
    }

    @PutMapping("/admin/contact")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateContact(@RequestBody ContactInfoDto dto) {
        return ResponseEntity.ok(cmsService.updateContact(dto));
    }
}

