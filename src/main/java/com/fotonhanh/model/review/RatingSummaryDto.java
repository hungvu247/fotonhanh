package com.fotonhanh.model.review;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RatingSummaryDto {
    private Long packageId;
    private Double avgRating;
    private Long reviewCount;
}