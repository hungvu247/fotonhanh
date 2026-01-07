package com.fotonhanh.mapper;

import com.fotonhanh.constant.ProjectStatus;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.ProjectEntity;
import com.fotonhanh.model.ProjectDTO;
import com.fotonhanh.model.ProjectPhotoDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectMapper {

    public ProjectDTO toDTO(ProjectEntity entity) {
        if (entity == null) return null;

        ProjectDTO dto = new ProjectDTO();
        dto.setId(entity.getId());
        if (entity.getBusinessProfile() != null) {
            dto.setBusinessProfileId(entity.getBusinessProfile().getUserId());
            dto.setBusinessProfileName(entity.getBusinessProfile().getName());
        }
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setProjectDate(entity.getProjectDate());
        dto.setLocation(entity.getLocation());
        dto.setCoverImageUrl(entity.getCoverImageUrl());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        if (entity.getPhotos() != null) {
            dto.setPhotos(entity.getPhotos().stream().map(photo -> {
                ProjectPhotoDTO p = new ProjectPhotoDTO();
                p.setId(photo.getId());
                p.setImageUrl(photo.getImageUrl());
                return p;
            }).toList());
        }

        return dto;
    }

    public ProjectEntity toEntity(ProjectDTO dto, BusinessProfileEntity businessProfile) {
        if (dto == null) return null;

        ProjectEntity entity = new ProjectEntity();
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setProjectDate(dto.getProjectDate());
        entity.setLocation(dto.getLocation());
        entity.setCoverImageUrl(dto.getCoverImageUrl());
        entity.setBusinessProfile(businessProfile);
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : ProjectStatus.PUBLIC);

        // photos sẽ được set riêng nếu cần
        return entity;
    }
}

