package com.fotonhanh.model.payment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class DepositMoneyDto {
    @NotNull(message = "Số tiền nạp vào không được trống")
    @Min(value = 10000, message = "Số tiền nạp vào ít nhất 10.000 VND")
    private Long money;
}
