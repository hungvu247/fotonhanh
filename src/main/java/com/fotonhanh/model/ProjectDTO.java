package com.fotonhanh.model;

import com.fotonhanh.constant.ProjectStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProjectDTO {
    private Long id;
    private Long businessProfileId;  // chỉ lưu id
    private String businessProfileName; // để FE hiển thị
    private String title;
    private String description;
    private LocalDate projectDate;
    private String location;
    private String clientName;
    private String coverImageUrl;
    private ProjectStatus status;    // thêm status
    private List<ProjectPhotoDTO> photos = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
