package com.fotonhanh.service.serviceImpl;
import com.fotonhanh.constant.BookingStatus;
import com.fotonhanh.entity.BookingEntity;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.ReviewEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.review.CreateReviewRequestDto;
import com.fotonhanh.model.review.ReviewResponseDto;
import com.fotonhanh.model.review.ReviewSummaryDTO;
import com.fotonhanh.repository.BookingRepository;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.ReviewRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.ReviewService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public ReviewResponseDto createReview(CreateReviewRequestDto requestDto, String token) {

        String username = jwtUtil.getUsernameFromToken(token);

        UserEntity customer = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User không hợp lệ từ token: " + username));
        Long customerId = customer.getId();

        BookingEntity booking = bookingRepository.findById(requestDto.getBookingId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));


        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedException("Bạn không có quyền đánh giá booking này");
        }

        Integer currentStatus = booking.getStatus();


        if (currentStatus == null || !currentStatus.equals(BookingStatus.COMPLETED.getValue())) {
            throw new IllegalStateException("Booking chưa hoàn thành, không thể đánh giá");
        }





        BusinessProfileEntity profile = booking.getBusinessProfile();


        ReviewEntity newReview = ReviewEntity.builder()
                .rating(requestDto.getRating())
                .comment(requestDto.getComment())
                .booking(booking)
                .customer(customer)
                .businessProfile(profile)
                .updatedCount(0)
                .build();

        ReviewEntity savedReview = reviewRepository.save(newReview);



        updateBusinessProfileRating(profile, requestDto.getRating());


        return mapToReviewResponseDto(savedReview);
    }


    private void updateBusinessProfileRating(BusinessProfileEntity profile, int newRating) {

        Page<ReviewEntity> reviews = reviewRepository.findAllByBusinessProfile_UserId(
                profile.getUserId(),
                PageRequest.of(0, 500)
        );

        long totalReviews = reviews.getTotalElements();

        if (totalReviews == 0) {
            profile.setRatingAvg((double) newRating);
        } else {
            double totalRatingSum = reviews.getContent().stream()
                    .mapToDouble(ReviewEntity::getRating)
                    .sum();

            double newAverage = totalRatingSum / totalReviews;
            profile.setRatingAvg(newAverage);
        }

        businessProfileRepository.save(profile);
    }

    @Override
    public PageResponse<ReviewResponseDto> getReviewsByBusinessProfile(Long businessProfileId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ReviewEntity> reviewPage = reviewRepository.findAllByBusinessProfile_UserId(businessProfileId, pageable);

        Page<ReviewResponseDto> dtoPage = reviewPage.map(this::mapToReviewResponseDto);
        return PageResponse.of(dtoPage);
    }
    @Override
    public PageResponse<ReviewResponseDto> getReviewsByServicePackage(Long packageId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<ReviewEntity> reviewPage = reviewRepository.findByBooking_ServicePackage_PackageId(packageId, pageable);

        Page<ReviewResponseDto> dtoPage = reviewPage.map(this::mapToReviewResponseDto);

        return PageResponse.of(dtoPage);
    }

    @Override
    public ReviewSummaryDTO getReviewSummary(Long businessProfileId) {
        ReviewSummaryDTO summary = reviewRepository.getReviewSummaryByBusinessProfileId(businessProfileId);


        if (summary == null || summary.getTotalReviews() == 0) {
            return new ReviewSummaryDTO(0, 0.0, 0, 0, 0, 0, 0);
        }


        double roundedAvg = Math.round(summary.getAverageRating() * 10.0) / 10.0;
        summary.setAverageRating(roundedAvg);

        return summary;
    }
    @Override
    @Transactional
    public ReviewResponseDto updateReview(Long reviewId, CreateReviewRequestDto requestDto, String token) {

        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity customer = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User không hợp lệ từ token: " + username));


        ReviewEntity review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy review"));


        if (!review.getCustomer().getId().equals(customer.getId())) {
            throw new AccessDeniedException("Bạn không có quyền sửa đánh giá này");
        }


        Integer currentUpdateCount = review.getUpdatedCount() != null ? review.getUpdatedCount() : 0;
        if (currentUpdateCount >= 1) {
            throw new IllegalStateException("Bạn đã sửa đánh giá rồi, không thể sửa thêm");
        }


        LocalDateTime createdAt = review.getCreatedAt().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();
        long daysDiff = ChronoUnit.DAYS.between(createdAt, now);

        if (daysDiff > 3) {
            throw new IllegalStateException("Đã quá 3 ngày kể từ lần đánh giá đầu, không thể sửa");
        }




        review.setRating(requestDto.getRating());
        review.setComment(requestDto.getComment());
        review.setUpdatedCount(currentUpdateCount + 1);

        ReviewEntity updatedReview = reviewRepository.save(review);

        recalculateBusinessProfileRating(review.getBusinessProfile());

        return mapToReviewResponseDto(updatedReview);
    }
    @Override
    public ReviewResponseDto getReviewByBookingId(Long bookingId) {
        ReviewEntity review = reviewRepository.findByBooking_BookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy review cho booking này"));

        return mapToReviewResponseDto(review);
    }
    private void recalculateBusinessProfileRating(BusinessProfileEntity profile) {
        Page<ReviewEntity> reviews = reviewRepository.findAllByBusinessProfile_UserId(
                profile.getUserId(),
                PageRequest.of(0, 500)
        );

        long totalReviews = reviews.getTotalElements();
        if (totalReviews == 0) return;

        double totalSum = reviews.getContent().stream()
                .mapToDouble(ReviewEntity::getRating)
                .sum();

        double newAverage = totalSum / totalReviews;
        profile.setRatingAvg(newAverage);
        businessProfileRepository.save(profile);
    }
    @Override
    @Transactional
    public void recalculateAllBusinessProfileRatings() {
        List<BusinessProfileEntity> allProfiles = businessProfileRepository.findAll();

        for (BusinessProfileEntity profile : allProfiles) {
            Page<ReviewEntity> reviews = reviewRepository.findAllByBusinessProfile_UserId(
                    profile.getUserId(),
                    PageRequest.of(0, 500)
            );

            long totalReviews = reviews.getTotalElements();

            if (totalReviews == 0) {
                profile.setRatingAvg(0.0);
            } else {
                double totalSum = reviews.getContent().stream()
                        .mapToDouble(ReviewEntity::getRating)
                        .sum();
                profile.setRatingAvg(totalSum / totalReviews);
            }

            businessProfileRepository.save(profile);
        }
    }

    private ReviewResponseDto mapToReviewResponseDto(ReviewEntity entity) {
        return ReviewResponseDto.builder()
                .reviewId(entity.getReviewId())
                .rating(entity.getRating())
                .comment(entity.getComment())
                .createdAt(entity.getCreatedAt())
                .updatedCount(entity.getUpdatedCount())
                .customerId(entity.getCustomer().getId())
                .customerName(entity.getCustomer().getFullName())
                .build();
    }
}