package com.fotonhanh.model.voucher;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UsingVoucherDTO {
    private Boolean isCreatedByAdmin;
    private String providerUsername;
}
