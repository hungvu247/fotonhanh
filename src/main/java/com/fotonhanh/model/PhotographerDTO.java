package com.fotonhanh.model;

import com.fotonhanh.constant.VerificationLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PhotographerDTO {
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private String phone;

    private VerificationLevel verificationLevel = VerificationLevel.NONE;
    private String coverImageUrl;
    private String businessName;
    private String province;
    private String district;
    private String address;
    private Boolean isVerified;
    private Double ratingAvg;
    private String imageUrl;
    private Boolean status;
    private Boolean isShowInfo;
    private String portfolioIntro;
    private int page = 0;
    private int size = 6;
    private List<ProjectDTO> projects;
    private int reviewCount;
    private Double ratingMin;
    private Double ratingMax;
}
