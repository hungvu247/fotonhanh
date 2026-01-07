package com.fotonhanh.model.invoice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class InvoiceCompletedResponse {
    private Long bookingId;
    private Integer status;
    private Date startDateTime;
    private Date endDateTime;
    private Date createdDate;
    private String invoiceCode;
    private Double totalPrice;
    private Double tax;
}
