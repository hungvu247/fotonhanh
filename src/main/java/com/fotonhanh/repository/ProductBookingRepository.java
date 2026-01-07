package com.fotonhanh.repository;

import com.fotonhanh.entity.ProductBookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductBookingRepository extends JpaRepository<ProductBookingEntity, Long> {
    @Query("SELECT p FROM ProductBookingEntity p WHERE p.booking.bookingId IN :bookingIds")
    List<ProductBookingEntity> findByBookingIds(@Param("bookingIds") List<Long> bookingIds);

    @Query("SELECT COALESCE(MAX(p.version), 0) FROM ProductBookingEntity p WHERE p.booking.bookingId = :bookingId")
    Integer findMaxVersionByBookingId(@Param("bookingId") Long bookingId);
}
