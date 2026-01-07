package com.fotonhanh.model.servicePackage;
import com.fotonhanh.constant.ApprovalStatus;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SearchServicePackageDto {
    private String keyword;

    private Long minPrice;
    private Long maxPrice;

    private Integer minDurationMinutes;
    private Integer maxDurationMinutes;

    private Integer minPhotos;
    private Integer maxPhotos;
    private Double minAvgRating;
    private Long   minReviewCount;
    private String description;
    private Long businessProfileId;
    private Long typeId;
    private Long categoryId;
    private String province;
    private String district;
    private ApprovalStatus approvalStatus;


}
