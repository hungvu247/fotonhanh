package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.schedule.ScheduleCreateDTO;
import com.fotonhanh.model.schedule.ScheduleResponseDTO;
import com.fotonhanh.model.schedule.ScheduleStatusRequestDTO;
import com.fotonhanh.model.schedule.UpdateScheduleRequestDTO;
import com.fotonhanh.service.ScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping("/create-schedule")
    public ResultInfo<?> createSchedule(@RequestBody @Valid ScheduleCreateDTO request,
                                        @RequestHeader("Authorization") String token) {
        log.info("Schedule creation request: {}", request);
        ScheduleResponseDTO result = scheduleService.createSchedule(request, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @PutMapping("/update-schedule")
    public ResultInfo<?> updateSchedule(@RequestBody @Valid UpdateScheduleRequestDTO request,
                                        @RequestHeader("Authorization") String token) {
        log.info("Schedule update request: {}", request);
        ScheduleResponseDTO result = scheduleService.updateScheduleWithOverlapCheck(request, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @PutMapping("/change-to-work-status")
    public ResultInfo<?> changeToWorkStatus(@RequestBody ScheduleStatusRequestDTO request) {  // Thêm @RequestParam
        ScheduleResponseDTO result = scheduleService.changeToWorkStatusWithLogic(request);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @PutMapping("/change-to-rest-status")
    public ResultInfo<?> changeToRestStatus(Long scheduleId) {

        ScheduleResponseDTO result = scheduleService.changeToRestStatus(scheduleId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @PostMapping("/set-rest-status")
    public ResultInfo<?> setRestStatus(@RequestBody ScheduleStatusRequestDTO request,
                                       @RequestHeader("Authorization") String token) {

        ScheduleResponseDTO result = scheduleService.setRestStatus(request, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }


    @GetMapping("/get-all/{service-package_id}")
    public ResultInfo<?> getAllByServicePackage(@PathVariable("service-package_id") Long servicePackageId) {
        List<ScheduleResponseDTO> result = scheduleService.getAllByServicePackage(servicePackageId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/get-all-by-provider/{provider_id}")
    public ResultInfo<?> getAllByProviderId(@PathVariable("provider_id") Long providerId) {
        List<ScheduleResponseDTO> result = scheduleService.getAllByProviderId(providerId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/get-all-by-provider")
    public ResultInfo<?> getAllByProvider(@RequestHeader("Authorization") String token) {
        List<ScheduleResponseDTO> result = scheduleService.getAllByProvider(token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @DeleteMapping("/delete/{schedule_id}")
    public ResultInfo<?> delete(@PathVariable("schedule_id") Long scheduleId) {
        String result = scheduleService.deleteSchedule(scheduleId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

}