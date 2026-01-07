package com.fotonhanh.service;

import com.fotonhanh.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProjectService {
    Page<ProjectDTO> searchProjects(ProjectSearchRequest req, Pageable pageable, String token);

    ProjectResponseDTO create(ProjectCreateDTO dto, List<MultipartFile> files, String token) throws IOException;

    Page<ProjectDTO> getProjectByBusiness_id(ProjectSearchRequest request);

    List<ProjectDTO> getByPhotographerId(Long id);

    ProjectResponseDTO delete(ProjectDTO dto);

    ProjectResponseDTO update(ProjectUpdateDTO dto, List<MultipartFile> newFiles) throws IOException;

}
