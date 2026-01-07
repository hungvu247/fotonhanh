package com.fotonhanh.model.voucher;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CheckVoucherRequestDTO {
    private String voucherCode;
    private BigDecimal money;
}
