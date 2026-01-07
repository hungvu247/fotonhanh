package com.fotonhanh.repository;


import com.fotonhanh.entity.BusinessProfileImageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessProfileImageRepository extends JpaRepository<BusinessProfileImageEntity, Integer> {
    List<BusinessProfileImageEntity> findByBusinessProfile_UserId(Long userId);
    List<BusinessProfileImageEntity> findByBusinessProfile_UserIdAndCaption(Long profileId, String caption);
    BusinessProfileImageEntity findFirstByBusinessProfile_UserIdAndCaption(Long userId,String caption);
}