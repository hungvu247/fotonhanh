package com.fotonhanh.model.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CreateBookingDto {
    private Long servicePackageId;

    //tiền cọc thực sự
    private Long price;
    //tổng sau khi cọc
    private Long fullPackagePrice;

    //cọc gốc
    private Long originalDeposit;

    private boolean isCustomBooking;

    private Integer paymentType;

    private String returnUrl;

    private Date startScheduleDate;
    private Date endScheduleDate;

    private String address;
    private String phoneNumber;
    private String notes;

    private Long serviceCartId;

    private List<Long> extraServiceIds;

    private List<Long> voucherIds;
}
