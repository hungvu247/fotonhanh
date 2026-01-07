package com.fotonhanh.repository;


import com.fotonhanh.entity.ProjectEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProjectRepository extends JpaRepository<ProjectEntity, Long>, JpaSpecificationExecutor<ProjectEntity> {
    @Query("SELECT p FROM ProjectEntity p WHERE p.businessProfile.userId = :photographerId")
    Page<ProjectEntity> findByPhotographerId(@Param("userId") Long photographerId, Pageable pageable);


    @Query("SELECT p FROM ProjectEntity p WHERE p.businessProfile.userId = :id")
    List<ProjectEntity> findAllById(@Param("userId") Long id);


    @Query("SELECT COUNT(p) > 0 FROM ProjectEntity p WHERE p.title = :title AND p.businessProfile.userId = :profileId")
    boolean existsByTitleAndBusinessProfileId(@Param("title") String title, @Param("profileId") Long profileId);

    // 2. Check trùng khi cập nhật (UPDATE)
    // Lưu ý: p.businessProfile.userId và p.id (id của Project)
    @Query("SELECT COUNT(p) > 0 FROM ProjectEntity p WHERE p.title = :title AND p.businessProfile.userId = :profileId AND p.id <> :projectId")
    boolean existsByTitleAndBusinessProfileIdAndIdNot(@Param("title") String title, @Param("profileId") Long profileId, @Param("projectId") Long projectId);


}