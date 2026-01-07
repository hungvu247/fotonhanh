package com.fotonhanh.controller;

import com.fotonhanh.constant.ApprovalStatus;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.request.ApprovalRequest;
import com.fotonhanh.model.request.ModifyPackageExtrasRequest;
import com.fotonhanh.model.servicePackage.SearchServicePackageDto;
import com.fotonhanh.model.servicePackage.ServicePackageDto;
import com.fotonhanh.service.ServicePackageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/service-package")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ServicePackageController {

    private final ServicePackageService service;


    @PostMapping
    public ResultInfo<?> create(
            @Valid @RequestBody ServicePackageDto payload,
            @RequestHeader("Authorization") String token
    ) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.create(payload, token))
                .message("Tạo gói dịch vụ thành công")
                .build();
    }

    @PutMapping("/{id}")
    public ResultInfo<?> update(
            @PathVariable Long id,
            @Valid @RequestBody ServicePackageDto payload,
            @RequestHeader("Authorization") String token
    ) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.update(id, payload, token))
                .message("Cập nhật thành công")
                .build();
    }

    @DeleteMapping("/{id}")
    public ResultInfo<?> deleteById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        service.deleteById(id, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa thành công")
                .build();
    }

    @PutMapping("/{id}/extra-services")
    public ResultInfo<?> updateExtraServices(
            @PathVariable Long id,
            @Valid @RequestBody ModifyPackageExtrasRequest request,
            @RequestHeader("Authorization") String token
    ) {
        ServicePackageDto updatedPackage = service.updateExtraServicesForPackage(id, request, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(updatedPackage)
                .message("Cập nhật dịch vụ đi kèm thành công")
                .build();
    }

    @PostMapping("/{id}/extra-services/add-multiple")
    public ResultInfo<?> addExtraServices(
            @PathVariable Long id,
            @Valid @RequestBody ModifyPackageExtrasRequest request,
            @RequestHeader("Authorization") String token
    ) {
        ServicePackageDto updatedPackage = service.addMultipleExtraServicesToPackage(id, request, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(updatedPackage)
                .message("Thêm dịch vụ đi kèm thành công")
                .build();
    }

    @PostMapping("/{id}/extra-services/remove-multiple")
    public ResultInfo<?> removeExtraServices(
            @PathVariable Long id,
            @Valid @RequestBody ModifyPackageExtrasRequest request,
            @RequestHeader("Authorization") String token
    ) {
        ServicePackageDto updatedPackage = service.removeMultipleExtraServicesFromPackage(id, request, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(updatedPackage)
                .message("Xóa dịch vụ đi kèm thành công")
                .build();
    }


    @GetMapping("/{id}")
    public ResultInfo<?> getById(@PathVariable Long id) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.getById(id))
                .message("OK")
                .build();
    }

    @GetMapping("/public/all")
    public ResultInfo<?> getAllPublic(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) Integer minDurationMinutes,
            @RequestParam(required = false) Integer maxDurationMinutes,
            @RequestParam(required = false) Integer minPhotos,
            @RequestParam(required = false) Integer maxPhotos,
            @RequestParam(required = false) Long businessProfileId,
            @RequestParam(required = false) Double minAvgRating,
            @RequestParam(required = false) Long minReviewCount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String district
    ) {
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            long tmp = minPrice;
            minPrice = maxPrice;
            maxPrice = tmp;
        }

        SearchServicePackageDto filter = SearchServicePackageDto.builder()
                .keyword(kw)
                .minPrice(minPrice).maxPrice(maxPrice)
                .minDurationMinutes(minDurationMinutes).maxDurationMinutes(maxDurationMinutes)
                .minPhotos(minPhotos).maxPhotos(maxPhotos)
                .businessProfileId(businessProfileId)
                .minAvgRating(minAvgRating)
                .minReviewCount(minReviewCount)
                .categoryId(categoryId)
                .province(province == null || province.isBlank() ? null : province.trim())
                .district(district == null || district.isBlank() ? null : district.trim())
                .build();

        filter.setApprovalStatus(ApprovalStatus.APPROVED);

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.getAll(filter, page, size, true))
                .message("OK")
                .build();
    }

    @GetMapping("/business/{businessProfileId}")
    public ResultInfo<?> getAllServicePackagesByBusinessProfileId(@PathVariable Long businessProfileId) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.getAllByBusinessProfileId(businessProfileId))
                .message("OK")
                .build();
    }

    @GetMapping
    public ResultInfo<?> getAllOwner(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) Integer minDurationMinutes,
            @RequestParam(required = false) Integer maxDurationMinutes,
            @RequestParam(required = false) Integer minPhotos,
            @RequestParam(required = false) Integer maxPhotos,
            @RequestParam(required = false) Double minAvgRating,
            @RequestParam(required = false) Long minReviewCount,
            @RequestParam(required = false) Long typeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String token
    ) {
        SearchServicePackageDto filter = SearchServicePackageDto.builder()
                .keyword(keyword == null || keyword.isBlank() ? null : keyword.trim())
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .minDurationMinutes(minDurationMinutes)
                .maxDurationMinutes(maxDurationMinutes)
                .minPhotos(minPhotos)
                .maxPhotos(maxPhotos)
                .minAvgRating(minAvgRating)
                .minReviewCount(minReviewCount)
                .typeId(typeId)
                .build();

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.getAllForOwner(filter, page, size, token))
                .message("OK")
                .build();
    }

    @GetMapping("/admin/pending")
    public ResultInfo<?> getPendingPackages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String token
    ) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.getPendingPackages(page, size, token))
                .message("OK")
                .build();
    }


    @GetMapping("/admin/pending/count")
    public ResultInfo<?> countPendingPackages(
            @RequestHeader("Authorization") String token
    ) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.countPendingPackages(token))
                .message("OK")
                .build();
    }


    @PutMapping("/admin/{id}/approval")
    public ResultInfo<?> approveOrRejectPackage(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request,
            @RequestHeader("Authorization") String token
    ) {
        ServicePackageDto result = service.approvePackage(id, request, token);
        String message = "APPROVED".equals(request.getApprovalStatus())
                ? "Đã duyệt gói dịch vụ"
                : "Đã từ chối gói dịch vụ";

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .message(message)
                .build();
    }

    @GetMapping("/admin/all")
    public ResultInfo<?> getAllAdmin(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) Integer minDurationMinutes,
            @RequestParam(required = false) Integer maxDurationMinutes,
            @RequestParam(required = false) Integer minPhotos,
            @RequestParam(required = false) Integer maxPhotos,
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minAvgRating,
            @RequestParam(required = false) Long minReviewCount,
            // Nếu sau này muốn filter theo trạng thái:
            @RequestParam(required = false) ApprovalStatus approvalStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String token
    ) {
        SearchServicePackageDto filter = SearchServicePackageDto.builder()
                .keyword(keyword == null || keyword.isBlank() ? null : keyword.trim())
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .minDurationMinutes(minDurationMinutes)
                .maxDurationMinutes(maxDurationMinutes)
                .minPhotos(minPhotos)
                .maxPhotos(maxPhotos)
                .minAvgRating(minAvgRating)
                .minReviewCount(minReviewCount)
                .typeId(typeId)
                .categoryId(categoryId)
                .approvalStatus(approvalStatus)
                .build();

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(service.getAllForAdmin(filter, page, size, token))
                .message("OK")
                .build();
    }


}
