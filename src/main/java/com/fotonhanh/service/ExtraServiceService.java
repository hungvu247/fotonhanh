package com.fotonhanh.service;

import com.fotonhanh.model.ExtraServiceDTO;
import com.fotonhanh.entity.ExtraServiceEntity;
import java.util.List;

public interface ExtraServiceService {
    ExtraServiceEntity createExtraService(ExtraServiceDTO dto);
    ExtraServiceDTO getExtraServiceById(Long id);


    List<ExtraServiceDTO> getAllExtraServicesForCurrentUser();
    ExtraServiceEntity updateExtraService(Long id, ExtraServiceDTO dto);
    void deleteExtraService(Long id);
}