package com.fotonhanh.model.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionFilterRequest {
    private Integer typeOfTransaction; // 0=Nạp, 1=Chuyển, 2=Rút, 3=Hoàn
    private Integer status;
    private String keyword;
}
