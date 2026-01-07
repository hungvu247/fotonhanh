package com.fotonhanh.mapper;


import com.fotonhanh.entity.ProjectEntity;
import com.fotonhanh.entity.ProjectPhotoEntity;
import com.fotonhanh.model.ProjectPhotoDTO;
import org.springframework.stereotype.Component;

@Component
public class ProjectPhotoMapper {

    public static ProjectPhotoDTO toDTO(ProjectPhotoEntity entity) {
        if (entity == null) return null;

        return ProjectPhotoDTO.builder()
                .id(entity.getId())
                .projectId(entity.getProject().getId())
                .imageUrl(entity.getImageUrl())
                .caption(entity.getCaption())
                .sortOrder(entity.getSortOrder())
                .uploadedAt(entity.getUploadedAt())
                .build();
    }

    public static ProjectPhotoEntity toEntity(ProjectPhotoDTO dto, ProjectEntity project) {
        if (dto == null) return null;

        return ProjectPhotoEntity.builder()
                .id(dto.getId())
                .project(project)
                .imageUrl(dto.getImageUrl())
                .caption(dto.getCaption())
                .sortOrder(dto.getSortOrder())
                .build();
    }
    public static ProjectPhotoEntity fromDTO(ProjectPhotoDTO dto, ProjectEntity project) {
        return ProjectPhotoEntity.builder()
                .imageUrl(dto.getImageUrl())
                .caption(dto.getCaption())
                .sortOrder(dto.getSortOrder())
                .project(project)
                .build();
    }
}