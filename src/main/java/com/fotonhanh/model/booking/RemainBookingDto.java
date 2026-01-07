package com.fotonhanh.model.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RemainBookingDto {
    private Long bookingId;
    private String cancelUrl;
    private Long price;
    private Integer paymentType;
}
