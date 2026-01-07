package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.review.CreateReviewRequestDto;
import com.fotonhanh.model.review.ReviewResponseDto;
import com.fotonhanh.model.review.ReviewSummaryDTO;
import com.fotonhanh.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResultInfo<?> createReview(
            @Valid @RequestBody CreateReviewRequestDto requestDto,
            @RequestHeader("Authorization") String token
    ) {
        var responseDto = reviewService.createReview(requestDto, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(responseDto)
                .message("Tạo đánh giá thành công")
                .build();
    }


    @GetMapping("/by-booking/{bookingId}")
    public ResultInfo<?> getReviewByBookingId(@PathVariable Long bookingId) {
        ReviewResponseDto response = reviewService.getReviewByBookingId(bookingId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(response)
                .message("OK")
                .build();
    }

    @PutMapping("/{reviewId}")
    public ResultInfo<?> updateReview(
            @PathVariable Long reviewId,
            @RequestBody CreateReviewRequestDto requestDto,
            @RequestHeader("Authorization") String token) {
        ReviewResponseDto response = reviewService.updateReview(reviewId, requestDto, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(response)
                .message("Cập nhật đánh giá thành công")
                .build();
    }

    @GetMapping("/public/business/{businessProfileId}")
    public ResultInfo<?> getReviewsByBusinessProfile(
            @PathVariable Long businessProfileId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageResponse = reviewService.getReviewsByBusinessProfile(businessProfileId, page, size);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(pageResponse)
                .message("OK")
                .build();
    }

    @GetMapping("/public/service-package/{packageId}")
    public ResultInfo<?> getReviewsByServicePackage(
            @PathVariable Long packageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageResponse = reviewService.getReviewsByServicePackage(packageId, page, size);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(pageResponse)
                .message("OK")
                .build();
    }

    @GetMapping("/public/business/{businessProfileId}/summary")
    public ResultInfo<ReviewSummaryDTO> getReviewSummary(
            @PathVariable Long businessProfileId
    ) {
        ReviewSummaryDTO summary = reviewService.getReviewSummary(businessProfileId);
        return ResultInfo.<ReviewSummaryDTO>builder()
                .status(ResultInfo.RESULT_OK)
                .data(summary)
                .message("OK")
                .build();
    }

    @PostMapping("/admin/recalculate-all-ratings")
    public ResultInfo<?> recalculateAllRatings() {
        reviewService.recalculateAllBusinessProfileRatings();
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đã tính lại rating thành công")
                .build();
    }
}