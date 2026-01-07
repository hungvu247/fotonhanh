package com.fotonhanh.repository;

import com.fotonhanh.entity.CustomRequestEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface CustomRequestRepository extends JpaRepository<CustomRequestEntity, Long> {
    Page<CustomRequestEntity> findByCreatedBy(String createdBy, Pageable pageable);
    Page<CustomRequestEntity> findByPhotographer_UserId(Long photographerId, Pageable pageable);
    Page<CustomRequestEntity> findByStatusAndCreatedBy(String status, String createdBy, Pageable pageable);
    Page<CustomRequestEntity> findByStatusAndPhotographer_UserId(String status, Long photographerId, Pageable pageable);

    @Query("""
SELECT cr FROM CustomRequestEntity cr WHERE
(:createdBy IS NULL OR cr.createdBy = :createdBy) AND
(:photographerUserId IS NULL OR cr.photographer.user.id = :photographerUserId) AND
(:status IS NULL OR cr.status = :status) AND
(:minDuration IS NULL OR cr.durationMinutes >= :minDuration) AND
(:maxDuration IS NULL OR cr.durationMinutes <= :maxDuration) AND
(:minPhotos IS NULL OR cr.numberOfPhotos >= :minPhotos) AND
(:maxPhotos IS NULL OR cr.numberOfPhotos <= :maxPhotos) AND
(:fromDate IS NULL OR cr.expectedDate >= :fromDate) AND
(:toDate IS NULL OR cr.expectedDate <= :toDate)
""")
    Page<CustomRequestEntity> search(
            @Param("status") String status,
            @Param("photographerUserId") Long photographerUserId,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration,
            @Param("minPhotos") Integer minPhotos,
            @Param("maxPhotos") Integer maxPhotos,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            @Param("createdBy") String createdBy,
            Pageable pageable
    );
    @Query("""
SELECT cr FROM CustomRequestEntity cr WHERE
(:createdBy IS NULL OR cr.createdBy = :createdBy) AND
(:photographerUserId IS NULL OR cr.customer.id = :photographerUserId) AND
(:status IS NULL OR cr.status = :status) AND
(:minDuration IS NULL OR cr.durationMinutes >= :minDuration) AND
(:maxDuration IS NULL OR cr.durationMinutes <= :maxDuration) AND
(:minPhotos IS NULL OR cr.numberOfPhotos >= :minPhotos) AND
(:maxPhotos IS NULL OR cr.numberOfPhotos <= :maxPhotos) AND
(:fromDate IS NULL OR cr.expectedDate >= :fromDate) AND
(:toDate IS NULL OR cr.expectedDate <= :toDate)
""")
    Page<CustomRequestEntity> searchByUser(
            @Param("status") String status,
            @Param("photographerUserId") Long photographerUserId,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration,
            @Param("minPhotos") Integer minPhotos,
            @Param("maxPhotos") Integer maxPhotos,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            @Param("createdBy") String createdBy,
            Pageable pageable
    );

}
