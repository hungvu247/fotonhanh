package com.fotonhanh.repository;

import com.fotonhanh.entity.BookingEntity;
import com.fotonhanh.entity.RoleEntity;
import com.fotonhanh.entity.ServicePackageEntity;
import com.fotonhanh.model.booking.BookingDto;
import com.fotonhanh.model.statistic.TopServiceDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Date;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    boolean existsByVouchers_VoucherId(Long voucherId);

    @Query("SELECT v.voucherId FROM BookingEntity b JOIN b.vouchers v " +
            "WHERE b.customer.id = :customerId AND b.status <> 3")
    List<Long> findUsedVoucherIdsByCustomer(@Param("customerId") Long customerId);

    BookingEntity getFirstByBookingId(Long bookingId);
    @Query("""
                SELECT new com.fotonhanh.model.booking.BookingDto(
                    b.bookingId,
                    b.createdAt,
                    b.updatedAt,
                    b.createdBy,
                    b.updatedBy,
                    c.username,
                    sp.name,
                    bp.name,
                    b.typeOfRequest,
                    b.status,
                    b.totalPrice,
                    b.deposit,
                    spi.imageUrl,
                    COALESCE(b.isPaidOffline, false),
                    r.reviewId,
                    sp.packageId,
                    bp.user.id,
                    r.rating,
                    r.comment,
                    b.startScheduleDate,
                    b.endScheduleDate,
                    b.address,
                    b.shootDoneDate,
                    b.isConfirmShootDone,
                    b.phoneNumber
                )
                FROM BookingEntity b
                LEFT JOIN b.customer c
                LEFT JOIN b.servicePackage sp
                LEFT JOIN b.businessProfile bp
                LEFT JOIN sp.images spi ON spi.isPrimary = TRUE 
                LEFT JOIN b.review r
                LEFT JOIN bp.user u
                WHERE b.bookingId = :id
            """)
    BookingDto getBookingDtoById(  @Param("id")Long bookingId);

    @Query("""
                SELECT new com.fotonhanh.model.booking.BookingDto(
                    b.bookingId,
                    b.createdAt,
                    b.updatedAt,
                    b.createdBy,
                    b.updatedBy,
                    c.username,
                    sp.name,
                    bp.name,
                    b.typeOfRequest,
                    b.status,
                    b.totalPrice,
                    b.deposit,
                    spi.imageUrl,
                    COALESCE(b.isPaidOffline, false),
                    r.reviewId,
                    sp.packageId,
                    bp.user.id,
                    b.startScheduleDate,
                    b.endScheduleDate,
                    b.address,
                    b.shootDoneDate,
                    b.isConfirmShootDone,
                    b.phoneNumber
                )
                FROM BookingEntity b
                LEFT JOIN b.customer c
                LEFT JOIN b.servicePackage sp
                LEFT JOIN b.businessProfile bp
                LEFT JOIN sp.images spi ON spi.isPrimary = TRUE 
                LEFT JOIN b.review r
                LEFT JOIN bp.user u
                WHERE (:status IS NULL OR b.status = :status)
                  AND (:keywords IS NULL OR c.fullName LIKE %:keywords% OR sp.name LIKE %:keywords%)
                  AND (:customerId IS NULL OR c.id = :customerId)
                  AND (:provideServiceId IS NULL OR bp.userId = :provideServiceId)
                   AND b.status != 7
                   AND b.paymentStatus != 0
                   AND (:startDate IS NULL OR b.startScheduleDate >= :startDate)
                   And (:endDate IS NULL OR b.startScheduleDate <= :endDate)
                ORDER BY b.updatedAt DESC
            """)
    Page<BookingDto> searchBookings(
            @Param("keywords") String keywords,
            @Param("status") Integer status,
            @Param("customerId") Long customerId,
            @Param("provideServiceId") Long provideServiceId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable);


    boolean existsByCustomer_IdAndBusinessProfile_UserIdAndStatusIn(
            Long customerId,
            Long businessProfileUserId,
            Collection<Integer> statuses // ví dụ [2,3] => CONFIRMED, PAID
    );

    boolean existsByCustomer_IdAndBusinessProfile_UserIdAndPaymentStatusIn(
            Long customerId,
            Long businessProfileUserId,
            Collection<Integer> statuses // ví dụ [2,3] => CONFIRMED, PAID
    );

    @Query("""
    SELECT b FROM BookingEntity b
    WHERE b.customer.id = :customerId
    AND b.servicePackage.packageId = :packageId
    AND b.status = 1
    AND b.paymentStatus = :paymentStatus

    AND b.startScheduleDate < :endDate
    AND b.endScheduleDate > :startDate
    ORDER BY b.createdAt DESC
""")
    List<BookingEntity> findPendingBookingsToReuse(
                                                    @Param("customerId") Long customerId,
                                                    @Param("packageId") Long packageId,
                                                    @Param("paymentStatus") Integer paymentStatus,
                                                    @Param("startDate") Date startDate,
                                                    @Param("endDate") Date endDate
    );
    @Query("""
        SELECT CASE WHEN COUNT(b) > 0 THEN TRUE ELSE FALSE END
        FROM BookingEntity b
        WHERE b.customer.id = :customerId
        AND b.servicePackage.packageId = :serviceId
        AND b.status NOT IN (3, 2)
        AND b.bookingId <> :excludeBookingId
        AND (
            (b.startScheduleDate <= :endDate AND b.endScheduleDate >= :startDate)
        )
    """)
    boolean existsOverlappingSchedule(
            @Param("customerId") Long customerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("serviceId") Long serviceId,
            @Param("excludeBookingId") Long excludeBookingId
    );


    @Query("""
    SELECT CASE WHEN COUNT(b) > 0 THEN TRUE ELSE FALSE END
    FROM BookingEntity b
    WHERE b.customer.id = :customerId
    AND b.servicePackage.packageId = :serviceId
    AND b.status NOT IN (3, 2)
    AND (:excludeBookingId IS NULL OR b.bookingId <> :excludeBookingId)
    
    AND (b.startScheduleDate < :endDate AND b.endScheduleDate > :startDate)
""")
    boolean existsOverlappingScheduleV2(
            @Param("customerId") Long customerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("serviceId") Long serviceId,
            @Param("excludeBookingId") Long excludeBookingId
    );


    @Query("""
    SELECT CASE WHEN COUNT(b) > 0 THEN TRUE ELSE FALSE END
    FROM BookingEntity b
    WHERE b.customer.id = :customerId
    AND b.servicePackage.packageId = :serviceId
    
    AND b.status NOT IN (3, 2, 4, 5, 6)
    
    AND b.phoneNumber = :phoneNumber
    AND b.address = :address

    AND (:excludeBookingId IS NULL OR b.bookingId <> :excludeBookingId)
    
    AND (
        b.startScheduleDate < :endDate 
        AND b.endScheduleDate > :startDate
    )
""")
    boolean existsOverlappingScheduleV3(
            @Param("customerId") Long customerId,
            @Param("serviceId") Long serviceId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("phoneNumber") String phoneNumber,
            @Param("address") String address,
            @Param("excludeBookingId") Long excludeBookingId
    );

    List<BookingEntity> findByStatusAndStartScheduleDateBetween(
            Integer status,
            Date startTime,
            Date endTime
    );

    @Query("SELECT COUNT(b) FROM BookingEntity b " +
            "WHERE b.servicePackage.packageId = :packageId " +
            "AND b.status = :completedStatus")
    Long countBookingsByPackageIdAndStatus(
            @Param("packageId") Long packageId,
            @Param("completedStatus") Integer completedStatus
    );


    @Query("""
    SELECT b
    FROM BookingEntity b
    WHERE b.businessProfile.userId = :providerId
    AND b.status = 0 
    AND (
        b.startScheduleDate < :endDate 
        AND 
        b.endScheduleDate > :startDate
    )
""")
    List<BookingEntity> findOverlappingBookingsWithStatusZero(
            @Param("providerId") Long providerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

    long countByBusinessProfile_UserIdAndStatus(Long photographerId, Integer status);
    @Query("SELECT COUNT(b) FROM BookingEntity b WHERE b.businessProfile.userId = :photographerId AND b.status = :status")
    long countCompletedBookings(@Param("photographerId") Long photographerId, @Param("status") Integer status);

    @Query(value = """
        SELECT 
            DATE_FORMAT(b.created_at, :format) AS timePeriod,
            COUNT(b.booking_id) AS bookingCount,
            COALESCE(SUM(b.total_price), 0) AS totalRevenue
        FROM bookings b
        WHERE b.created_at BETWEEN :startDate AND :endDate
        GROUP BY timePeriod
        ORDER BY timePeriod
    """, nativeQuery = true)
    List<Object[]> findStatsByTimePeriodNative(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("format") String format);


    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) FROM BookingEntity b WHERE b.customer.id = :userId AND b.status = 3")
    Long calculateMyTotalSpent(Long userId);

    // 2. Đếm tổng số booking của khách
    @Query("SELECT COUNT(b) FROM BookingEntity b WHERE b.customer.id = :userId")
    Long countMyTotalBookings(Long userId);

    // 3. Đếm booking theo trạng thái của khách
    @Query("SELECT COUNT(b) FROM BookingEntity b WHERE b.customer.id = :userId AND b.status = :status")
    Long countMyBookingByStatus(Long userId, Integer status);

    // 4. Tìm gói dịch vụ khách hay đặt nhất
    // Sắp xếp giảm dần theo số lượng, lấy 1 cái đầu tiên
    @Query("SELECT new com.fotonhanh.model.statistic.TopServiceDTO(s.name, COUNT(b), SUM(b.totalPrice)) " +
            "FROM BookingEntity b JOIN b.servicePackage s " +
            "WHERE b.customer.id = :userId AND b.status IN (1, 3, 5, 6) " +
            "GROUP BY s.packageId, s.name " +
            "ORDER BY COUNT(b) DESC")
    List<TopServiceDTO> findMyFavoriteService(Long userId, Pageable pageable);

    List<BookingEntity> findAllByStatusAndStartScheduleDateBefore(Integer status, Date currentDate);
    @Query("SELECT b FROM BookingEntity b WHERE b.status = 1 " +
            "AND b.shootDoneDate IS NOT NULL " +
            "AND (b.isConfirmShootDone IS NULL OR b.isConfirmShootDone = false) " +
            "AND b.shootDoneDate <= :thresholdTime")
    List<BookingEntity> findBookingsAutoConfirmCandidate(@Param("thresholdTime") Date thresholdTime);
}