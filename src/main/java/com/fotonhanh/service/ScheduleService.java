package com.fotonhanh.service;

import com.fotonhanh.model.schedule.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ScheduleService {

    ScheduleResponseDTO createSchedule(ScheduleCreateDTO scheduleCreateDTO, String token);
    ScheduleResponseDTO updateSchedule(ScheduleCreateDTO scheduleCreateDTO, Long scheduleId, String token);
    List<ScheduleResponseDTO> getAllByServicePackage(Long servicePackageId);
    List<ScheduleResponseDTO> getAllByProvider(String token);
    List<ScheduleResponseDTO> getAllByProviderId(Long providerId);
    ScheduleResponseDTO changeToWorkStatus(Long scheduleId);
    ScheduleResponseDTO changeToRestStatus(Long scheduleId);
    ScheduleResponseDTO setRestStatus(ScheduleStatusRequestDTO request, String token);
    ScheduleResponseDTO changeToWorkStatusWithLogic(ScheduleStatusRequestDTO  request);
    ScheduleResponseDTO updateScheduleWithOverlapCheck(UpdateScheduleRequestDTO request, String token);
    String deleteSchedule(Long scheduleId);
}