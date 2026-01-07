package com.fotonhanh.model.statistic;


import lombok.Data;

import java.time.LocalDate;

@Data
public class TransactionFilterRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private String granularity = "MONTHLY"; // DAILY, MONTHLY, YEARLY
    private Integer status;                 // 1=PAID, 2=PENDING, 3=FAILED
    private Integer paymentMethod;          // 1=VNPay, 2=Momo, 3=Card
    private String search;                  // search theo bookingId hoặc toAccountNumber
    private int page = 0;
    private int size = 20;

    public LocalDate getStartDate() {
        return startDate != null ? startDate : LocalDate.now().minusMonths(1); // 1 tháng trước
    }

    public LocalDate getEndDate() {
        return endDate != null ? endDate : LocalDate.now(); // hôm nay
    }
}
