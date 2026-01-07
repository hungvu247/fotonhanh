package com.fotonhanh.model.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PayoutDto {
    private Long amount;
    private String toBin;
    private String toAccountNumber;
}
