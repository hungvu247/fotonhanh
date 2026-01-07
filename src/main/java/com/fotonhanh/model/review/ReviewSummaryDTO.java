package com.fotonhanh.model.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewSummaryDTO {
    private long totalReviews;
    private double averageRating;
    private long count5Star;
    private long count4Star;
    private long count3Star;
    private long count2Star;
    private long count1Star;
}
