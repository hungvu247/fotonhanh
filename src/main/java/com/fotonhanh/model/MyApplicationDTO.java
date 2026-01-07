package com.fotonhanh.model;

import com.fotonhanh.constant.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MyApplicationDTO {
    private Long id;
    private String fullName;
    private String phoneNumber;
    private String portfolioUrl;
    private String bio;
    private ApplicationStatus status;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
    private List<ApplicationFileDTO> files;
}
/*    private Long id;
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
    private List<ApplicationFileDTO> files;*/
