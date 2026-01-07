package com.fotonhanh.model.payment;

import lombok.Data;

@Data
public class CheatBalanceRequest {
    private Long userId;
    private Double amount;
}
