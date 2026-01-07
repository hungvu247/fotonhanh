package com.fotonhanh.model;

import com.fotonhanh.constant.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchVerificationApplicationDto {
    private ApplicationStatus status; // optional
    private Date fromDate;            // optional
    private Date toDate;              // optional
    private Integer page;             // optional
    private Integer size;             // optional
}