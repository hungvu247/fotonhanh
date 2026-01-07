package com.fotonhanh.controller;

import com.fotonhanh.entity.ServicePackageImageEntity;
import com.fotonhanh.service.ServicePackageImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/service-package-images") // Endpoint base
@RequiredArgsConstructor
public class ServicePackageImageController {

    private final ServicePackageImageService packageImageService;


    @PostMapping("/{packageId}/upload-multiple")
    public List<ServicePackageImageEntity> uploadMultiple(
            @PathVariable long packageId,
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "caption", required = false) String caption
    ) throws IOException {
        return packageImageService.uploadMultiple(packageId, files, caption);
    }


    @GetMapping("/{packageId}")
    public List<ServicePackageImageEntity> getImages(@PathVariable Long packageId) {
        return packageImageService.getImages(packageId);
    }


    @PutMapping("/{imageId}/set-primary")
    public ServicePackageImageEntity setPrimary(@PathVariable Integer imageId) {
        return packageImageService.setPrimaryImage(imageId);
    }


    @DeleteMapping("/{imageId}")
    public void deleteImage(@PathVariable Integer imageId) throws IOException {
        packageImageService.deleteImage(imageId);
    }
}