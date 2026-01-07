package com.fotonhanh.controller;

import com.fotonhanh.model.*;
import com.fotonhanh.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjectResponseDTO> create(
            @RequestPart("project") ProjectCreateDTO dto,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @RequestHeader("Authorization") String token
    ) throws IOException {
        return ResponseEntity.ok(projectService.create(dto, files, token));
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjectResponseDTO> update(
            @RequestPart("project") ProjectUpdateDTO dto,
            @RequestPart(value = "newFiles", required = false) List<MultipartFile> newFiles
    ) throws IOException {
        return ResponseEntity.ok(projectService.update(dto, newFiles));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> delete(@PathVariable Long id) {
        ProjectDTO dto = new ProjectDTO();
        dto.setId(id);

        return ResponseEntity.ok(projectService.delete(dto));
    }

    @GetMapping("/photographer/{id}")
    public ResponseEntity<List<ProjectDTO>> getByPhotographerId(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getByPhotographerId(id));
    }

    @PostMapping("/search-projects")
    public ResponseEntity<Page<ProjectDTO>> searchProject(
            @RequestBody ProjectSearchRequest request,
            @RequestHeader("Authorization") String token) {

        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        Page<ProjectDTO> result = projectService.searchProjects(request, pageable, token);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/get-projects")
    public ResponseEntity<Page<ProjectDTO>> getProjectByBusiness_id(@RequestBody ProjectSearchRequest request) {
        Page<ProjectDTO> result = projectService.getProjectByBusiness_id(request);
        return ResponseEntity.ok(result);
    }
}