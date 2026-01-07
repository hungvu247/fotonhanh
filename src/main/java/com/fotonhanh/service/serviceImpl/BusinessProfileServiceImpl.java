package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.model.LocationDTO;
import com.fotonhanh.model.StudioBasicInfoProjection;
import com.fotonhanh.model.studio.StudioInformationDTO;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.service.BusinessProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.payos.exception.NotFoundException;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BusinessProfileServiceImpl implements BusinessProfileService {

    private final BusinessProfileRepository businessProfileRepository;

    @Override
    public StudioInformationDTO getStudioInformationById(Long studioId) {
        StudioBasicInfoProjection basic = businessProfileRepository.getStudioBasicInfo(studioId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tiệm ảnh!"));
        StudioInformationDTO dto = StudioInformationDTO.builder()
                .studioName(basic.getStudioName())
                .numberOfBooking(basic.getNumberOfBooking())
                .numberOfReviews(basic.getNumberOfReviews())
                .imgCoverUrl(basic.getImgCoverUrl())
                .imgAvtUrl(basic.getImgAvtUrl())
                .phoneNumber(basic.getPhoneNumber())
                .email(basic.getEmail())
                .linkFacebook(basic.getLinkFacebook())
                .linkInstagram(basic.getLinkInstagram())
                .linkWebsite(basic.getLinkWebsite())
                .linkTiktok(basic.getLinkTiktok())
                .rating(basic.getRating())
                .isVerified(basic.getIsVerified() != null ? basic.getIsVerified() : false)
                .build();
        List<LocationDTO> locations = businessProfileRepository.getLocationsByStudioId(studioId);
        dto.setLocations(locations);

        log.info("Studio information: {}", dto);
        return dto;
    }
}
