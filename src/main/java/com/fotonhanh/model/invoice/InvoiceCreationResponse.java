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
public class InvoiceCreationResponse {
    private String invoiceCode;
    private Date releaseDate;
    private Date dueDate;
    private String customerName;
    private String packageServiceName;

    private Double totalPrice;
    private String description;
    private Double tax;
}
