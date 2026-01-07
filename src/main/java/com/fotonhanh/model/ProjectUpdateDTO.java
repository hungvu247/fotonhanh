package com.fotonhanh.model;

import lombok.Data;
import java.util.List;

@Data
public class ProjectUpdateDTO {
    private Long id;
    private String projectName;
    private String description;
    private String location;
    private String status;
    private String projectDate;

    // Danh sách các ảnh CŨ muốn giữ lại (có thể đã sửa caption/thứ tự)
    private List<ProjectPhotoDTO> existingPhotos;

    // Danh sách thông tin cho các ảnh MỚI (caption, sortOrder)
    // Số lượng phần tử trong list này phải khớp với số lượng file upload
    private List<ProjectPhotoDTO> newPhotoMeta;
}