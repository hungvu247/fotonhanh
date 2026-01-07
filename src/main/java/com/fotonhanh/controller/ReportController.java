package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.report.BookingDetailDto;
import com.fotonhanh.model.report.BookingReportByBPDto;
import com.fotonhanh.model.report.BookingReportByDayDto;
import com.fotonhanh.model.report.LoyalCustomerDto;
import com.fotonhanh.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/reports/bookings")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ReportController {

    private final ReportService reportService;


    private Date toDate(LocalDateTime ldt) {
        return ldt == null ? null : Date.from(ldt.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant());
    }


    @GetMapping("/by-business-profile")
    public ResultInfo<?> byBusinessProfile(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) List<Integer> statuses,
            @RequestParam(required = false) List<Integer> paymentStatuses,
            @RequestParam(required = false) List<Integer> typesOfRequest,
            @RequestParam(required = false) List<Long> businessProfileIds,
            @RequestHeader("Authorization") String token
    ) {
        List<BookingReportByBPDto> data = reportService.getBookingReportByBusinessProfile(
                toDate(fromDate),
                toDate(toDate),
                statuses, paymentStatuses, typesOfRequest, businessProfileIds,
                token
        );

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .message("OK")
                .build();
    }


    @GetMapping("/by-day")
    public ResultInfo<?> byDay(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) List<Integer> statuses,
            @RequestParam(required = false) List<Integer> paymentStatuses,
            @RequestParam(required = false) List<Integer> typesOfRequest,
            @RequestParam(required = false) List<Long> businessProfileIds,
            @RequestHeader("Authorization") String token
    ) {
        List<BookingReportByDayDto> data = reportService.getBookingReportByDay(
                toDate(fromDate),
                toDate(toDate),
                statuses, paymentStatuses, typesOfRequest, businessProfileIds,
                token
        );

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .message("OK")
                .build();
    }


    @GetMapping("/details-by-day")
    public ResultInfo<?> detailsByDay(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate targetDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) List<Integer> statuses,
            @RequestParam(required = false) List<Integer> paymentStatuses,
            @RequestHeader("Authorization") String token
    ) {
        List<BookingDetailDto> data = reportService.getBookingDetailsByDay(
                targetDate.toString(),
                toDate(fromDate),
                toDate(toDate),
                statuses,
                paymentStatuses,
                token
        );

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .message("OK")
                .build();
    }


    @GetMapping("/loyal-customers")
    public ResultInfo<List<LoyalCustomerDto>> getTopLoyalCustomers(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestHeader("Authorization") String token
    ) {
        List<LoyalCustomerDto> data = reportService.getTopLoyalCustomers(
                toDate(fromDate),
                toDate(toDate),
                token
        );

        return ResultInfo.<List<LoyalCustomerDto>>builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .message("OK")
                .build();
    }
}