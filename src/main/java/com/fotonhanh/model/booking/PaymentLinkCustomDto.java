package com.fotonhanh.model.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PaymentLinkCustomDto {
    private PaymentLinkItem paymentLinkItem;
    private Long price;
    private List<Long> bookingIds;
    private String bookingIdStrings;
}
