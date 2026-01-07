package com.fotonhanh.service;

import com.fotonhanh.entity.VerificationApplicationEntity;
import com.fotonhanh.model.ApplicationRequestDTO;
import com.fotonhanh.model.ApplicationSummaryDTO;
import com.fotonhanh.model.SearchVerificationApplicationDto;
import com.fotonhanh.model.studio.DuplicateCheckDTO;
import com.fotonhanh.model.studio.StudioRegistrationRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ApplicationService {
    void submitApplication(ApplicationRequestDTO dto, String username) ;
    VerificationApplicationEntity updateStudioApplication(
            StudioRegistrationRequest request,
            String username,
            List<MultipartFile> files
    );

    List<ApplicationSummaryDTO> searchMyApplications(SearchVerificationApplicationDto filter, String principalName);

    // Studio registration unified here
    DuplicateCheckDTO validateStudioRegistration(StudioRegistrationRequest request, String username);
    void submitStudioRegistration(StudioRegistrationRequest request, String username, List<MultipartFile> files) throws IOException;
}
