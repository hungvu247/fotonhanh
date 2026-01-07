package com.fotonhanh.model.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyalCustomerDto {
    private Long customerId;
    private String customerName;
    private Long bookingCount;
    private Long totalRevenue;
}