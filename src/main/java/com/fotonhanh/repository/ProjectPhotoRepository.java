package com.fotonhanh.repository;

import com.fotonhanh.entity.ProjectPhotoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectPhotoRepository extends JpaRepository<ProjectPhotoEntity, Long> {



    List<ProjectPhotoEntity> findByProjectIdOrderBySortOrderAsc(Long projectId);
}