package com.fotonhanh.controller;

import com.fotonhanh.constant.BookingStatus;
import com.fotonhanh.entity.TransactionEntity;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.servicePackage.PackageStatDTO;
import com.fotonhanh.model.servicePackage.TimeBasedStatDTO;
import com.fotonhanh.model.statistic.*;
import com.fotonhanh.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class StatisticController {

    private final StatisticsService statisticsService;

    @GetMapping("/photographers/by-location")
    public ResultInfo<?> getPhotographerLocationStats() {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(statisticsService.getPhotographerStatsByLocation())
                .build();
    }

    @GetMapping("/search-location")
    public ResultInfo<?> searchByLocation(
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String ward) {

        LocationSearchStatsResponse result = statisticsService.searchStatsByLocation(province, district, ward);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/packages/performance")
    public ResultInfo<?> getPackagePerformance(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status, // Lọc theo Status Booking (VD: COMPLETED)
            @RequestParam(required = false) String searchKeyword, // Tìm kiếm theo tên gói/category
            Pageable pageable) {

        Page<PackageStatDTO> result = statisticsService.getPackagePerformance(
                categoryId, status, searchKeyword, pageable);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/time-series")
    public ResultInfo<?> getTimeSeriesStats(
            // SỬA: Thay Date thành String
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "MONTHLY") String granularity) {

        List<TimeBasedStatDTO> result = statisticsService.getTimeSeriesStats(

                startDate,
                endDate,
                granularity);

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/categories")
    public ResultInfo<?> getStatsByCategory() {

        List<PackageStatDTO> result = statisticsService.getStatsByCategory();
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/bookings/statuses")
    public ResultInfo<?> getBookingStatuses() {
        List<StatusDTO> statuses = List.of(
                new StatusDTO(BookingStatus.CONFIRMED.getValue(), BookingStatus.CONFIRMED.getDescription()),
                new StatusDTO(BookingStatus.REJECT.getValue(), BookingStatus.REJECT.getDescription()),
                new StatusDTO(BookingStatus.PENDING.getValue(), BookingStatus.PENDING.getDescription()),
                new StatusDTO(BookingStatus.SHOOT_DONE.getValue(), BookingStatus.SHOOT_DONE.getDescription()),
                new StatusDTO(BookingStatus.COMPLETED.getValue(), BookingStatus.COMPLETED.getDescription()),
                new StatusDTO(BookingStatus.CANCELLED.getValue(), BookingStatus.CANCELLED.getDescription()),
                new StatusDTO(BookingStatus.WAIT_PAY_FULL.getValue(), BookingStatus.WAIT_PAY_FULL.getDescription())

        );
        log.info("Size of list: {}", statuses.size());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(statuses)
                .build();
    }

    @GetMapping("/overview")
    public ResultInfo<?> getOverview(TransactionFilterRequest filter) {

        TransactionStatOverviewDTO result = statisticsService.getOverview(filter);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/time-series-transaction")
    public ResultInfo<?> getTimeSeries(TransactionFilterRequest filter) {

        List<TransactionTimeSeriesDTO> result = statisticsService.getTimeSeries(filter);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/payment-methods")
    public ResultInfo<?> getPaymentMethods(TransactionFilterRequest filter) {
        List<PaymentMethodStatDTO> result = statisticsService.getPaymentMethodStats(filter);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @GetMapping("/list")
    public ResultInfo<?> getTransactionList(TransactionFilterRequest filter, Pageable pageable) {
        Page<TransactionEntity> result = statisticsService.searchTransactions(filter, pageable);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

}
