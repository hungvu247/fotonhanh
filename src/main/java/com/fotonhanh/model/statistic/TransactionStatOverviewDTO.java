package com.fotonhanh.model.statistic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionStatOverviewDTO {
    private Long totalTransactions;
    private Long successfulTransactions;
    private Double successRate; // %
    private Double totalRevenue; // tổng tiền đã thu được
    private Double averageTransactionValue;
}
