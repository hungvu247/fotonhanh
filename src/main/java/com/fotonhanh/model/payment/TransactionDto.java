package com.fotonhanh.model.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDto {
    private Long id;
    private Double amount;
    private Integer paymentMethod;
    private Integer status;
    private String bankName;
    private String bankBin;
    private Date createdAt;
    private Integer typeOfTransaction;
}