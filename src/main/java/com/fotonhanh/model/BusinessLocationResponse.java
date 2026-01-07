package com.fotonhanh.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BusinessLocationResponse {
    private Long id;
    private String phone;
    private String province;
    private String district;
    private String ward;
    private String addressLine;
    private Boolean primaryAddress;
    private Date updatedAt;
}

