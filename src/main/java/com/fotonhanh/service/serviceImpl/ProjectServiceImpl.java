package com.fotonhanh.service.serviceImpl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fotonhanh.constant.ProjectStatus;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.ProjectEntity;
import com.fotonhanh.entity.ProjectPhotoEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.mapper.ProjectMapper;
import com.fotonhanh.mapper.ProjectPhotoMapper;
import com.fotonhanh.model.*;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.ProjectPhotoRepository;
import com.fotonhanh.repository.ProjectRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.ProjectService;
import com.fotonhanh.specification.ProjectSpecification;
import com.fotonhanh.util.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepo;
    private final ProjectPhotoRepository photoRepo;
    private final BusinessProfileRepository profileRepo;
    private final UserRepository userRepository;
    private final ProjectPhotoMapper projectPhotoMapper;
    private final ProjectMapper projectMapper;
    private final JwtUtil jwtUtil;
    private final Cloudinary cloudinary;

    public String upload(MultipartFile file) throws IOException {
        Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("folder", "uploads"));
        return uploadResult.get("secure_url").toString();
    }

    @Override
    public Page<ProjectDTO> searchProjects(ProjectSearchRequest req, Pageable pageable, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null) {
            throw new IllegalArgumentException("Token không hợp lệ hoặc hết hạn");
        }
        UserEntity user = userRepository.getFirstByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("Không tìm thấy user với username: " + username);
        }
        return projectRepo.findAll(ProjectSpecification.search(req, user.getId()), pageable)
                .map(projectMapper::toDTO);
    }


    @Override
    @Transactional
    public ProjectResponseDTO create(ProjectCreateDTO dto, List<MultipartFile> files, String token) throws IOException {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        BusinessProfileEntity profile = profileRepo.getFirstByUserId(user.getId());
        ProjectEntity project = projectRepo.save(
                ProjectEntity.builder()
                        .title(dto.getProjectName())
                        .description(dto.getDescription())
                        .status(dto.getStatus())
                        .businessProfile(profile)
                        .build()
        );
        List<ProjectPhotoEntity> photoEntities = new ArrayList<>();
        if (files != null && dto.getPhotos() != null) {
            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                ProjectPhotoDTO p = dto.getPhotos().get(i);
                String url = upload(file);
                ProjectPhotoEntity photo = ProjectPhotoEntity.builder()
                        .project(project)
                        .imageUrl(url)
                        .caption(p.getCaption())
                        .sortOrder(p.getSortOrder())
                        .build();
                photoEntities.add(photo);
            }
            photoRepo.saveAll(photoEntities);
        }
        return ProjectResponseDTO.builder()
                .id(project.getId())
                .projectName(project.getTitle())
                .description(project.getDescription())
                .status(project.getStatus())
                .photos(photoEntities.stream()
                        .map(ProjectPhotoMapper::toDTO)
                        .toList())
                .build();
    }

    @Override
    public Page<ProjectDTO> getProjectByBusiness_id(ProjectSearchRequest request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        return projectRepo.findByPhotographerId(request.getBusinessProfileId(), pageable)
                .map(projectMapper::toDTO);
    }

    @Override
    public List<ProjectDTO> getByPhotographerId(Long id) {

        List<ProjectEntity> projectEntities = projectRepo.findAllById(id);
        return projectEntities.stream()
                .filter(project -> project.getStatus() == ProjectStatus.PUBLIC)
                .map(projectMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponseDTO update(@NotNull ProjectUpdateDTO dto, List<MultipartFile> newFiles) throws IOException {
        ProjectEntity project = projectRepo.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        project.setTitle(dto.getProjectName());
        project.setDescription(dto.getDescription());
        project.setLocation(dto.getLocation());
        project.setStatus(ProjectStatus.valueOf(dto.getStatus())); // Cẩn thận try-catch Enum
        if (dto.getProjectDate() != null && !dto.getProjectDate().isEmpty()) {
            project.setProjectDate(LocalDate.parse(dto.getProjectDate()));
        }
        List<ProjectPhotoEntity> currentPhotos = project.getPhotos();
        List<Long> keepPhotoIds = new ArrayList<>();
        if (dto.getExistingPhotos() != null) {
            for (ProjectPhotoDTO pDto : dto.getExistingPhotos()) {
                keepPhotoIds.add(pDto.getId());
                currentPhotos.stream()
                        .filter(p -> p.getId().equals(pDto.getId()))
                        .findFirst()
                        .ifPresent(p -> {
                            p.setCaption(pDto.getCaption());
                            p.setSortOrder(pDto.getSortOrder());
                        });
            }
        }
        List<ProjectPhotoEntity> photosToDelete = currentPhotos.stream()
                .filter(p -> !keepPhotoIds.contains(p.getId()))
                .toList();
        for (ProjectPhotoEntity p : photosToDelete) {
            project.getPhotos().remove(p);
        }
        if (newFiles != null && !newFiles.isEmpty()) {
            for (int i = 0; i < newFiles.size(); i++) {
                MultipartFile file = newFiles.get(i);
                String caption = "";
                Integer sortOrder = 0;
                if (dto.getNewPhotoMeta() != null && dto.getNewPhotoMeta().size() > i) {
                    caption = dto.getNewPhotoMeta().get(i).getCaption();
                    sortOrder = dto.getNewPhotoMeta().get(i).getSortOrder();
                }
                String url = upload(file);
                ProjectPhotoEntity newPhoto = ProjectPhotoEntity.builder()
                        .project(project)
                        .imageUrl(url)
                        .caption(caption)
                        .sortOrder(sortOrder)
                        .build();

                project.getPhotos().add(newPhoto);
            }
        }
        ProjectEntity savedProject = projectRepo.save(project);
        return toProjectResponseDTO(savedProject);
    }

    private ProjectResponseDTO toProjectResponseDTO(ProjectEntity project) {
        return ProjectResponseDTO.builder()
                .id(project.getId())
                .projectName(project.getTitle())
                .description(project.getDescription())
                .status(project.getStatus())
                .photos(project.getPhotos().stream()
                        .map(ProjectPhotoMapper::toDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    @Override
    @Transactional
    public ProjectResponseDTO delete(ProjectDTO dto) {
        ProjectEntity project = projectRepo.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + dto.getId()));
        ProjectResponseDTO response = toProjectResponseDTO(project);
        projectRepo.delete(project);
        return response;
    }
}
