package com.fotonhanh.model.booking;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchBookingDto {
    private String keywords;
    private Integer status;
    private Integer paymentStatus;
    private Date startDate;
    private Date endDate;
    private Long customerId;
    private Long provideServiceId;
    private Boolean isForCustomer;
    private Integer page;
    private Integer size;
}