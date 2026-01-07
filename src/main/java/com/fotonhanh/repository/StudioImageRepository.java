package com.fotonhanh.repository;

import com.fotonhanh.entity.BusinessProfileImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository

public interface StudioImageRepository extends JpaRepository<BusinessProfileImageEntity, Integer> {
    List<BusinessProfileImageEntity> findByBusinessProfile_UserId(long userId);
}
