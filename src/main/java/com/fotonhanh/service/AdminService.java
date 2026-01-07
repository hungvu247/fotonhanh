package com.fotonhanh.service;

import com.fotonhanh.constant.ApplicationStatus;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.model.ApplicationSummaryDTO;
import com.fotonhanh.model.AdminApplicationSearchDto;

import java.util.List;

public interface AdminService {
    void approveApplication(Long applicationId, String reviewerName);
    void rejectApplication(Long applicationId, String reason, String reviewerName);
    List<ApplicationSummaryDTO> getPendingApplications();
    List<ApplicationSummaryDTO> getApplications(ApplicationStatus status);
    List<ApplicationSummaryDTO> searchApplications(AdminApplicationSearchDto filter,String token);

    // Studio list (from users + business profiles)
    org.springframework.data.domain.Page<BusinessProfileEntity> searchStudios(
            com.fotonhanh.model.SearchStudioDto filter,
            org.springframework.data.domain.Pageable pageable
    );
}
