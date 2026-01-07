package com.fotonhanh.model.statistic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopServiceDTO {
    private String serviceName;
    private Long bookingCount;
    private Long totalRevenue;
}
