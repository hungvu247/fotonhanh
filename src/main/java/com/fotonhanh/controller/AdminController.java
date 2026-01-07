package com.fotonhanh.controller;

import com.fotonhanh.annotation.Permission;
import com.fotonhanh.constant.ApplicationStatus;
import com.fotonhanh.constant.RoleType;
import com.fotonhanh.entity.BannerEntity;
import com.fotonhanh.model.*;
import com.fotonhanh.model.admin.AdminUserDto;
import com.fotonhanh.model.admin.TransactionFilterRequest;
import com.fotonhanh.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")

public class AdminController {

    private final AdminService adminService;
    private final BannerService bannerService;
    private final CloudinaryService cloudinaryService;
    private final TransactionService transactionService;
    private final AdminUserService adminUserService;

    @Permission(roles = {RoleType.ROLE_ADMIN}, message = "Chỉ admin mới được call api này")
    @PostMapping("/transactions")
    public ResultInfo<?> getAllTransactions(@RequestBody Request<TransactionFilterRequest> payload) {
        return ResultInfo
                .builder()
                .status(ResultInfo.RESULT_OK)
                .message("Ok")
                .data(transactionService.getAllForAdmin(payload.getDataRequest(),
                        payload.getPageRequest().getPage(),
                        payload.getPageRequest().getSize()))
                .build();
    }

    @GetMapping("/applications")
    public ResultInfo<List<ApplicationSummaryDTO>> getApplications(@RequestParam(required = false) ApplicationStatus status) {
        List<ApplicationSummaryDTO> apps = adminService.getApplications(status);
        return ResultInfo.<List<ApplicationSummaryDTO>>builder()
                .status(ResultInfo.RESULT_OK)
                .data(apps)
                .build();
    }

    @PostMapping("/applications/search")
    public ResultInfo<List<ApplicationSummaryDTO>> searchApplications(@RequestBody(required = false) AdminApplicationSearchDto filter,
                                                                      @RequestHeader("Authorization") String token) {
        List<ApplicationSummaryDTO> apps = adminService.searchApplications(filter, token);
        return ResultInfo.<List<ApplicationSummaryDTO>>builder()
                .status(ResultInfo.RESULT_OK)
                .data(apps)
                .build();
    }

    @GetMapping("/applications/pending")
    public ResultInfo<List<ApplicationSummaryDTO>> getPendingApplications() {
        List<ApplicationSummaryDTO> pendingApps = adminService.getPendingApplications();
        return ResultInfo.<List<ApplicationSummaryDTO>>builder()
                .status(ResultInfo.RESULT_OK)
                .data(pendingApps)
                .build();
    }

    @PostMapping("/applications/{applicationId}/approve")
    public ResultInfo<?> approveApplication(@PathVariable Long applicationId) {
        String reviewer = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        adminService.approveApplication(applicationId, reviewer);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Duyệt đơn thành công")
                .build();
    }

    @PostMapping("/applications/{applicationId}/reject")
    public ResultInfo<?> rejectApplication(@PathVariable Long applicationId,
                                           @RequestBody RejectionRequestDTO request) {
        String reviewer = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        adminService.rejectApplication(applicationId, request.getReason(), reviewer);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Từ chối đơn thành công")
                .build();
    }

    @PostMapping("/studios/search")
    public ResultInfo<?> searchStudios(@RequestBody(required = false) SearchStudioDto filter) {
        int page = (filter != null && filter.getPage() != null) ? filter.getPage() : 0;
        int size = (filter != null && filter.getSize() != null) ? filter.getSize() : 20;
      Pageable pageable = PageRequest.of(page, size);
        var data = adminService.searchStudios(filter, pageable);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .build();
    }

    // Banner Admin CRUD
    @GetMapping("/banners")
    public ResultInfo<?> listBanners(@RequestParam(required = false) String placement,
                                     @RequestParam(required = false) String status) {
        java.util.List<BannerEntity> data = bannerService.listBanners(placement, status);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .build();
    }

    @PostMapping("/banners")
    public ResultInfo<?> createBanner(@RequestBody BannerEntity payload) {
        if (payload.getTitle() == null || payload.getTitle().isBlank()) {
            return ResultInfo.builder()
                    .status(ResultInfo.RESULT_NOK)
                    .message("Tiêu đề không được để trống")
                    .build();
        }
        if (payload.getPlacement() == null || payload.getPlacement().isBlank()) {
            return ResultInfo.builder()
                    .status(ResultInfo.RESULT_NOK)
                    .message("Vị trí không được để trống")
                    .build();
        }
        if (payload.getStatus() == null || payload.getStatus().isBlank()) {
            payload.setStatus("Draft");
        }
        if (payload.getActive() == null) {
            payload.setActive(Boolean.FALSE);
        }
        BannerEntity saved = bannerService.createBanner(payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tạo banner thành công")
                .data(saved)
                .build();
    }

    @PutMapping("/banners/{id}")
    public ResultInfo<?> updateBanner(@PathVariable Long id, @RequestBody BannerEntity payload) {
        BannerEntity saved = bannerService.updateBanner(id, payload);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Sửa banner thành công")
                .data(saved)
                .build();
    }

    @DeleteMapping("/banners/{id}")
    public ResultInfo<?> deleteBanner(@PathVariable Long id) {
        boolean deleted = bannerService.deleteBanner(id);
        if (!deleted) {
            return ResultInfo.builder()
                    .status(ResultInfo.RESULT_NOK)
                    .message("Không tìm thấy banner")
                    .build();
        }
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa banner thành công")
                .build();
    }

    // Upload ảnh banner: trả về URL để dùng vào imageUrl khi tạo/sửa
    @PostMapping(value = "/banners/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultInfo<?> uploadBannerImage(@RequestParam("file") MultipartFile file)
            throws java.io.IOException {
        String url = cloudinaryService.uploadFileTo(file, "banners");
        java.util.Map<String, Object> data = java.util.Map.of("url", url);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Upload thành công")
                .data(data)
                .build();
    }

    @GetMapping
    public ResultInfo<?> listUsers(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size,
                                   @RequestParam(required = false) String keyword) {
        PageResponse<AdminUserDto> data = adminUserService.listUsers(page, size, keyword);
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(data).build();
    }


}
