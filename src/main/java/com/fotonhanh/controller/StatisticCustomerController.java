package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.statistic.CustomerPersonalStatisticDTO;
import com.fotonhanh.service.StatisticService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistic")
@RequiredArgsConstructor
public class StatisticCustomerController {

    // Khai báo Interface, Spring tự tìm Impl để inject
    private final StatisticService statisticService;

    @GetMapping("/my-dashboard")
    public ResultInfo<?> getMyDashboard(@RequestHeader("Authorization") String token) {
        CustomerPersonalStatisticDTO data = statisticService.getMyStatistics(token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .message("Lấy thống kê cá nhân thành công")
                .build();
    }
}