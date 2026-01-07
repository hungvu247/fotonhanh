package com.fotonhanh.model.statistic;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodStatDTO {
    private String method;        // "VNPay", "Momo", "Card"
    private Long count;
    private Double amount;
    private Double percentage;
}
