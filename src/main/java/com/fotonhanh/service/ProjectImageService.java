package com.fotonhanh.service;

import com.fotonhanh.entity.ProjectPhotoEntity;
import com.fotonhanh.model.ProjectPhotoDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProjectImageService {
    ProjectPhotoDTO create(ProjectPhotoDTO dto);

    ProjectPhotoDTO update(Long id, ProjectPhotoDTO dto);

    void delete(Long id);

    ProjectPhotoDTO getById(Long id);

    List<ProjectPhotoDTO> getByProject(Long projectId);
}
