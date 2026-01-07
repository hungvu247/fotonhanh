package com.fotonhanh.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
public class ApplicationSummaryDTO {
    private Long id;
    private String fullName;
    private String userEmail;
    private String phoneNumber;
    private String portfolioUrl;
    private String bio;
    private String province;
    private String district;
    private String ward;
    private String address;
    private LocalDateTime createdAt;
    private String status;
    private String reason;
    private List<ApplicationFileDTO> files;
}
