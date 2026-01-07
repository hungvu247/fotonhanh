package com.fotonhanh.controller;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.BussinessProfileImageService;
import com.fotonhanh.service.UserService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/business-profile-images")
@RequiredArgsConstructor
public class BusinessProfileImageController {

    private final BussinessProfileImageService studioImageService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/upload-multiple")
    public ResultInfo<?> uploadMultipleByOwner(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "caption", required = false) String caption,
            // THÊM DÒNG NÀY:
            @RequestParam(value = "isPrimary", required = false, defaultValue = "false"
            ) Boolean isPrimary,
            @RequestHeader("Authorization") String token

    ) throws IOException {

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tải ảnh lên thành công")
                .data(studioImageService.uploadMultiple(token, files, caption, isPrimary))
                .build();
    }

    @GetMapping("/owner-images")
    public ResultInfo<?> getOwnerImages(@RequestHeader("Authorization") String token) {
        String currentUsername = jwtUtil.getUsernameFromToken(token);
        UserEntity userEntity = userService.getUserByUserName(currentUsername);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy ảnh lên thành công")
                .data(studioImageService.getImages(userEntity.getId()))
                .build();
    }

    @PostMapping("/{studioId}/upload-multiple")
    public ResultInfo<?> uploadMultiple(
            @PathVariable long studioId,
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "caption", required = false) String caption,
            @RequestParam(value = "isPrimary", required = false, defaultValue = "false") Boolean isPrimary,
            @RequestHeader("Authorization") String token
    ) throws IOException {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tải ảnh lên thành công")
                .data(studioImageService.uploadMultiple(token, files, caption, isPrimary))
                .build();
    }


    // Gallery
    @GetMapping("/{studioId}")
    public ResultInfo<?> getImages(@PathVariable Long studioId) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tải ảnh lên thành công")
                .data(studioImageService.getImages(studioId))
                .build();

    }


    // Set ảnh chính
    @PutMapping("/{imageId}/set-primary")
    public ResultInfo<?> setPrimary(@PathVariable Integer imageId) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đặt mặc định thành công")
                .data(studioImageService.setPrimaryImage(imageId))
                .build();
    }

    // Update caption
    @PutMapping("/{imageId}/caption")
    public ResultInfo<?> updateCaption(
            @PathVariable Integer imageId,
            @RequestParam("caption") String caption
    ) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tải ảnh lên thành công")
                .data(studioImageService.updateCaption(imageId, caption))
                .build();
    }

    // Delete
    @DeleteMapping("/{imageId}")
    public void deleteImage(@PathVariable Integer imageId) throws IOException {
        studioImageService.deleteImage(imageId);
    }
}