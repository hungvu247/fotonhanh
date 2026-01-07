package com.fotonhanh.repository;

import com.fotonhanh.entity.ExtraServiceImageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExtraServiceImageRepository extends JpaRepository<ExtraServiceImageEntity, Integer> {


    List<ExtraServiceImageEntity> findByExtraService_ExtraServiceId(Long extraServiceId);
    Page<ExtraServiceImageEntity> findByExtraService_ExtraServiceId(Long extraServiceId, Pageable pageable);
    long countByExtraService_ExtraServiceId(Long extraServiceId);
    List<ExtraServiceImageEntity> findByExtraService_ExtraServiceIdIn(List<Long> extraServiceIds);
}