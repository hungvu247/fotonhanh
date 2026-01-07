package com.fotonhanh.model.statistic;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionTimeSeriesDTO {
    private String timePeriod;     // "2025-12", "2025-12-10", "2025"
    private Long transactionCount;
    private Long successfulCount;
    private Double totalAmount;
}