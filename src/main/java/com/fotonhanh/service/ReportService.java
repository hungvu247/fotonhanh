package com.fotonhanh.service;

import com.fotonhanh.model.report.BookingDetailDto;
import com.fotonhanh.model.report.BookingReportByBPDto;
import com.fotonhanh.model.report.BookingReportByDayDto;
import com.fotonhanh.model.report.LoyalCustomerDto;

import java.util.Date;
import java.util.List;

public interface ReportService {

    List<BookingReportByBPDto> getBookingReportByBusinessProfile(
            Date fromDate,
            Date toDate,
            List<Integer> statuses,
            List<Integer> paymentStatuses,
            List<Integer> typesOfRequest,
            List<Long> businessProfileIds,
            String token
    );

    List<BookingReportByDayDto> getBookingReportByDay(
            Date fromDate,
            Date toDate,
            List<Integer> statuses,
            List<Integer> paymentStatuses,
            List<Integer> typesOfRequest,
            List<Long> businessProfileIds,
            String token
    );

    List<BookingDetailDto> getBookingDetailsByDay(
            String targetDate,
            Date fromDate,
            Date toDate,
            List<Integer> statuses,
            List<Integer> paymentStatuses,
            String token
    );

    List<LoyalCustomerDto> getTopLoyalCustomers(
            Date fromDate,
            Date toDate,
            String token
    );
}