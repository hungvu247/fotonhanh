package com.fotonhanh.service;

import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.review.CreateReviewRequestDto;
import com.fotonhanh.model.review.ReviewResponseDto;
import com.fotonhanh.model.review.ReviewSummaryDTO;

public interface ReviewService {


    ReviewResponseDto createReview(CreateReviewRequestDto requestDto, String token);

    PageResponse<ReviewResponseDto> getReviewsByBusinessProfile(Long businessProfileId, int page, int size);
    PageResponse<ReviewResponseDto> getReviewsByServicePackage(Long packageId, int page, int size);
    ReviewSummaryDTO getReviewSummary(Long businessProfileId);
    ReviewResponseDto updateReview(Long reviewId, CreateReviewRequestDto requestDto, String token);

    ReviewResponseDto getReviewByBookingId(Long bookingId);
    void recalculateAllBusinessProfileRatings();
}