package com.fotonhanh.model.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CancelRequestResultDto {
    private boolean allowed;
    private int refundPercent; // 0..100
}

