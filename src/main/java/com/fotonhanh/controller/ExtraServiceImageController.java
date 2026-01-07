package com.fotonhanh.controller;

import com.fotonhanh.entity.ExtraServiceImageEntity;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.ExtraServiceImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/extra-services-images")
@RequiredArgsConstructor
public class ExtraServiceImageController {

    private final ExtraServiceImageService imageService;


    @PostMapping("/upload")
    public ResultInfo<?> uploadImage(
            @RequestParam("extraServiceId") Long extraServiceId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "caption", required = false) String caption) throws IOException {

        ExtraServiceImageEntity image = imageService.uploadImage(extraServiceId, file, caption);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(image)
                .message("Upload ảnh thành công")
                .build();
    }


    @GetMapping("/{extraServiceId}")
    public ResultInfo<?> getImages(@PathVariable Long extraServiceId) {
        List<ExtraServiceImageEntity> images = imageService.getImages(extraServiceId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(images)
                .message("OK")
                .build();
    }


    @PostMapping("/set-primary/{imageId}")
    public ResultInfo<?> setPrimaryImage(@PathVariable Integer imageId) throws IOException {
        ExtraServiceImageEntity image = imageService.setPrimaryImage(imageId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(image)
                .message("Đặt ảnh bìa thành công")
                .build();
    }


    @DeleteMapping("/{imageId}")
    public ResultInfo<?> deleteImage(@PathVariable("imageId") Integer imageId) throws IOException {
        imageService.deleteImage(imageId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa ảnh thành công")
                .build();
    }
}