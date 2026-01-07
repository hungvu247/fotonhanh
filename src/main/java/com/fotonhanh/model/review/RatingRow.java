package com.fotonhanh.model.review;

public interface RatingRow {
    Long getPackageId();
    Double getAvgRating();
    Long getReviewCount();
    Long getBookingCount();
}
