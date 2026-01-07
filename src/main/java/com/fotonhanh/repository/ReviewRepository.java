package com.fotonhanh.repository;

import com.fotonhanh.entity.ReviewEntity;
import com.fotonhanh.model.review.RatingSummaryDto;
import com.fotonhanh.model.review.ReviewSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;



@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {

    Optional<ReviewEntity> findByBooking_BookingId(Long bookingId);

    Page<ReviewEntity> findAllByBusinessProfile_UserId(Long businessProfileId, Pageable pageable);
    Page<ReviewEntity> findByBooking_ServicePackage_PackageId(Long packageId, Pageable pageable);
    @Query("""
        select new com.fotonhanh.model.review.RatingSummaryDto(
            r.booking.servicePackage.packageId,
            avg(r.rating),
            count(r.reviewId)
        )
        from ReviewEntity r
        where r.booking.servicePackage.packageId in :ids
        group by r.booking.servicePackage.packageId
    """)
    List<RatingSummaryDto> findRatingSummaryByPackageIds(@Param("ids") List<Long> packageIds);

    // ReviewRepository.java
    @Query("""
    SELECT new com.fotonhanh.model.review.ReviewSummaryDTO(
        COALESCE(COUNT(r), 0),
        COALESCE(AVG(r.rating), 0.0),
        COALESCE(SUM(CASE WHEN r.rating = 5 THEN 1 ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN r.rating = 4 THEN 1 ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN r.rating = 3 THEN 1 ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN r.rating = 2 THEN 1 ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN r.rating = 1 THEN 1 ELSE 0 END), 0)
    )
    FROM ReviewEntity r 
    WHERE r.businessProfile.userId = :businessProfileId
    """)
    ReviewSummaryDTO getReviewSummaryByBusinessProfileId(@Param("businessProfileId") Long businessProfileId);
}