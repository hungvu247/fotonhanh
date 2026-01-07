package com.fotonhanh.model.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankVietQrDto {
    private Integer id;
    private String name;
    private String code;
    private String bin;
    private String shortName;
    private String logo;
    private Integer transferSupported;
    private Integer lookupSupported;

    @JsonProperty("short_name")
    private String shortNameAlt;

    private Integer support;

    @JsonProperty("isTransfer")
    private Integer isTransfer;

    @JsonProperty("swift_code")
    private String swiftCode;
}

