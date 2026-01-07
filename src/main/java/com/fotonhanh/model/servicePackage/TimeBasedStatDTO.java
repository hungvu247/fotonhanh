package com.fotonhanh.model.servicePackage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor   // BẮT BUỘC PHẢI CÓ DÒNG NÀY
public class TimeBasedStatDTO {

    private String timePeriod;
    private Long bookingCount;
    private Long totalRevenue;
}

