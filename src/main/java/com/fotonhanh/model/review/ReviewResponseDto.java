package com.fotonhanh.model.review;

import lombok.Builder;
import lombok.Data;
import java.util.Date;

@Data
@Builder
public class ReviewResponseDto {
    private Long reviewId;
    private Integer rating;
    private String comment;
    private Date createdAt;
    private Integer updatedCount;
    private Long customerId;
    private String customerName;
    private String customerAvatarUrl;
}