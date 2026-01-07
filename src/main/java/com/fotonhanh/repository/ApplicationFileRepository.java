package com.fotonhanh.repository;

import com.fotonhanh.entity.ApplicationFileEntity;
import com.fotonhanh.entity.BusinessLocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationFileRepository extends JpaRepository<ApplicationFileEntity, Long> {
}
