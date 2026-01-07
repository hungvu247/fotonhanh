package com.fotonhanh.model;


import com.fotonhanh.constant.ProjectStatus;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponseDTO {

    private Long id;
    private String projectName;
    private String description;
    private ProjectStatus status = ProjectStatus.PUBLIC;
    private List<ProjectPhotoDTO> photos; // trả về các ảnh thuộc project
}