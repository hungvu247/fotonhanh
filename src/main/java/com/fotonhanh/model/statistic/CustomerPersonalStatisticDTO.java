package com.fotonhanh.model.statistic;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class CustomerPersonalStatisticDTO {
    private Long totalSpent;         // Tổng tiền đã chi (Chỉ tính đơn hoàn tất)
    private Long totalBookings;      // Tổng số lần đặt lịch
    private Long completedBookings;  // Số buổi chụp đã hoàn thành
    private Long cancelledBookings;  // Số buổi đã hủy

    private Map<String, Long> myBookingStatus;

    private String favoriteService;
    private Long favoriteServiceCount;
}