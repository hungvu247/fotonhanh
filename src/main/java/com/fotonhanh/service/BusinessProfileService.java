package com.fotonhanh.service;


import com.fotonhanh.model.studio.StudioInformationDTO;

public interface BusinessProfileService {

    StudioInformationDTO getStudioInformationById(Long studioId);
}
