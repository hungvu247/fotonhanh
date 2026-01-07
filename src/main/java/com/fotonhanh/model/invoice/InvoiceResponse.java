package com.fotonhanh.model.invoice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class InvoiceResponse {
    private String invoiceCode;
    private Date releaseDate;
    private Date dueDate;
    private String customerName;
    private String customerEmail;
    private String customerPhoneNumber;
    private String customerAddress;
    private String serviceName;
    private String providerName;
    private String providerEmail;
    private Long servicePrice;
    private Date startDate;
    private Date endDate;
    private Double tax;
    private Double totalPrice;
}
