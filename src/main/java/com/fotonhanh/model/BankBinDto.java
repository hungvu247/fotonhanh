package com.fotonhanh.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankBinDto {

    private Integer id;

    private String bankCode;

    private String bankName;

    private String bin;

    private String logo;

}
