package com.fotonhanh.model;

import com.fotonhanh.constant.ProjectStatus;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectCreateDTO {

    private String projectName;
    private String description;
    private Long businessProfileId;
    private ProjectStatus status = ProjectStatus.PUBLIC;
    private List<ProjectPhotoDTO> photos;  // danh sách ảnh gửi lên
}