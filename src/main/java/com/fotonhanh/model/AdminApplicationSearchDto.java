package com.fotonhanh.model;

import lombok.Data;

import java.util.Date;

@Data
public class AdminApplicationSearchDto {
    private Date fromDate;
    private Date toDate;
    // Allow blank/empty in payload without failing deserialization
    private String status;
    // true = ASC, false = DESC; null defaults to DESC
    private Boolean sortIdAsc;
}
