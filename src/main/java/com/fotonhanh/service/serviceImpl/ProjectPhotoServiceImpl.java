package com.fotonhanh.service.serviceImpl;


import com.fotonhanh.entity.ProjectEntity;
import com.fotonhanh.entity.ProjectPhotoEntity;
import com.fotonhanh.mapper.ProjectPhotoMapper;
import com.fotonhanh.model.ProjectPhotoDTO;
import com.fotonhanh.repository.ProjectPhotoRepository;
import com.fotonhanh.repository.ProjectRepository;
import com.fotonhanh.service.ProjectImageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectPhotoServiceImpl implements ProjectImageService {

    private final ProjectPhotoRepository photoRepo;
    private final ProjectRepository projectRepo;

    @Override
    public ProjectPhotoDTO create(ProjectPhotoDTO dto) {

        ProjectEntity project = projectRepo.findById(dto.getProjectId())
                .orElseThrow(() -> new EntityNotFoundException("Project không tồn tại"));

        ProjectPhotoEntity entity = ProjectPhotoMapper.toEntity(dto, project);

        return ProjectPhotoMapper.toDTO(photoRepo.save(entity));
    }

    @Override
    public ProjectPhotoDTO update(Long id, ProjectPhotoDTO dto) {

        ProjectPhotoEntity entity = photoRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Photo không tồn tại"));

        entity.setImageUrl(dto.getImageUrl());
        entity.setCaption(dto.getCaption());
        entity.setSortOrder(dto.getSortOrder());

        return ProjectPhotoMapper.toDTO(photoRepo.save(entity));
    }

    @Override
    public void delete(Long id) {
        photoRepo.deleteById(id);
    }

    @Override
    public ProjectPhotoDTO getById(Long id) {
        return photoRepo.findById(id)
                .map(ProjectPhotoMapper::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("Photo không tồn tại"));
    }

    @Override
    public List<ProjectPhotoDTO> getByProject(Long projectId) {
        return photoRepo.findByProjectIdOrderBySortOrderAsc(projectId)
                .stream()
                .map(ProjectPhotoMapper::toDTO)
                .toList();
    }
}
