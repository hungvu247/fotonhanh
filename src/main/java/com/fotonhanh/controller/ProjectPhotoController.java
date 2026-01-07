package com.fotonhanh.controller;

import com.fotonhanh.model.ProjectPhotoDTO;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.ProjectImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/project-photos")
@RequiredArgsConstructor
public class ProjectPhotoController {

    private final ProjectImageService photoService;

    @PostMapping
    public ResultInfo<?> create(@RequestBody ProjectPhotoDTO dto) {

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Tạo project thành công")
                .data(photoService.create(dto))
                .build();
    }

    @PutMapping("/{id}")
    public ResultInfo<?> update(@PathVariable Long id, @RequestBody ProjectPhotoDTO dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Cập nhật dự án thành công")
                .data(photoService.update(id, dto))
                .build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        photoService.delete(id);
        return ResponseEntity.noContent().build();

    }

    @GetMapping("/{id}")
    public ResultInfo<?> getById(@PathVariable Long id) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin dự án thành công")
                .data(photoService.getById(id))
                .build();
    }

    @GetMapping("/project/{projectId}")
    public ResultInfo<?> getByProject(@PathVariable Long projectId) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin dự án thành công")
                .data(photoService.getByProject(projectId))
                .build();

    }
}