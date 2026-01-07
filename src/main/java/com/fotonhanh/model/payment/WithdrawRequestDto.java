package com.fotonhanh.model.payment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WithdrawRequestDto {
    private Double amount;
    private String bankBin;
    private String bankName;
    private String accountNumber;
    private String accountName;
}