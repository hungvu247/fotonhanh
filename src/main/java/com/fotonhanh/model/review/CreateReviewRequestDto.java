package com.fotonhanh.model.review; // (Bạn có thể tạo package 'model.review')

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateReviewRequestDto {

    @NotNull(message = "Booking ID không được để trống")
    private Long bookingId;

    @NotNull(message = "Rating không được để trống")
    @Min(value = 1, message = "Rating thấp nhất là 1")
    @Max(value = 5, message = "Rating cao nhất là 5")
    private Integer rating;

    private String comment;
}