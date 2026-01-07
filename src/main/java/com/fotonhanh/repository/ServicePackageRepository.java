package com.fotonhanh.repository;

import com.fotonhanh.constant.ApprovalStatus;
import com.fotonhanh.entity.ServicePackageEntity;
import com.fotonhanh.model.booking.SelectServiceDto;
import com.fotonhanh.model.review.RatingRow;
import com.fotonhanh.model.servicePackage.PackageStatDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.fotonhanh.model.servicePackage.TimeBasedStatDTO;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServicePackageRepository extends
        JpaRepository<ServicePackageEntity, Long>,
        JpaSpecificationExecutor<ServicePackageEntity> {

    @Query("""
            SELECT sp
            FROM ServicePackageEntity sp
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(sp.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(sp.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<ServicePackageEntity> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query(value = """
            select * from service_packages where photographer_id = ?  or studio_id = ?;
            """, nativeQuery = true
    )
    Optional<ServicePackageEntity> findServicePackageByOwnerId(Long id);

    ServicePackageEntity getFirstByPackageId(Long serviceId);

//    List<ServicePackageEntity> findByBusinessProfile_UserId(Long userId);

//    @Query("select new com.fotonhanh.model.booking.SelectServiceDto(s.packageId, s.name)" +
//            " from ServicePackageEntity s where s.businessProfile.userId = :userId")
//    List<SelectServiceDto> getServiceByBusinessProfile_UserId(Long userId);
    List<ServicePackageEntity> findByPackageIdIn(List<Long> ids);
    @Query("""
    SELECT CASE WHEN COUNT(b) > 0 THEN TRUE ELSE FALSE END
    FROM BookingEntity b
    WHERE b.servicePackage.packageId = :packageId
""")
    boolean hasBookings(@Param("packageId") Long packageId);

    List<ServicePackageEntity> findByTypeServicePackage_BusinessProfile_UserId(Long userId);

    @Query("""
    select 
        sp.packageId as packageId,
        coalesce(avg(r.rating), 0) as avgRating,
        count(distinct r.reviewId) as reviewCount,
        count(distinct b.bookingId) as bookingCount
    from ServicePackageEntity sp
    left join ReviewEntity r on r.booking.servicePackage.packageId = sp.packageId
    left join BookingEntity b on b.servicePackage.packageId = sp.packageId
    where (:keyword is null or :keyword = ''
           or lower(sp.name) like lower(concat('%', :keyword, '%'))
           or lower(sp.description) like lower(concat('%', :keyword, '%')))
      and (:minPrice is null or sp.price >= :minPrice)
      and (:maxPrice is null or sp.price <= :maxPrice)
      and (:minDuration is null or sp.durationMinutes >= :minDuration)
      and (:maxDuration is null or sp.durationMinutes <= :maxDuration)
      and (:minPhotos is null or sp.numberOfPhotos >= :minPhotos)
      and (:maxPhotos is null or sp.numberOfPhotos <= :maxPhotos)
      and (:businessProfileId is null or sp.typeServicePackage.businessProfile.userId = :businessProfileId)
      and (:typeId is null or sp.typeServicePackage.typeId = :typeId)
      and (:categoryId is null or sp.category.id = :categoryId)
      and (:activeOnly = false or sp.active = true)
      and (:approvalStatus IS NULL OR sp.approvalStatus = :approvalStatus)
      and (
            ( (:province is null or :province = '') and (:district is null or :district = '') )
            or exists (
                select 1
                from BusinessLocationEntity bl
                where bl.user.id = sp.typeServicePackage.businessProfile.userId
               
                  and (:province is null or :province = '' or lower(bl.province) like lower(concat('%', :province, '%')))
                  and (:district is null or :district = '' or lower(bl.district) like lower(concat('%', :district, '%')))
            )
      )
    group by sp.packageId
    having (:minAvgRating is null or coalesce(avg(r.rating), 0) >= :minAvgRating)
       and (:minReviewCount is null or count(distinct r.reviewId) >= :minReviewCount)
    order by coalesce(avg(r.rating), 0) desc, count(distinct b.bookingId) desc
""")
    Page<RatingRow> searchAgg(
            @Param("keyword") String keyword,
            @Param("minPrice") Long minPrice,
            @Param("maxPrice") Long maxPrice,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration,
            @Param("minPhotos") Integer minPhotos,
            @Param("maxPhotos") Integer maxPhotos,
            @Param("businessProfileId") Long businessProfileId,
            @Param("minAvgRating") Double minAvgRating,
            @Param("minReviewCount") Long minReviewCount,
            @Param("typeId") Long typeId,
            @Param("categoryId") Long id,
            @Param("province") String province,
            @Param("district") String district,
            @Param("approvalStatus") ApprovalStatus approvalStatus,
            @Param("activeOnly") boolean activeOnly,
            Pageable pageable
    );


    @Query("SELECT p FROM ServicePackageEntity p LEFT JOIN FETCH p.includedExtraServices WHERE p.packageId = :id")
    Optional<ServicePackageEntity> findByIdWithExtraServices(@Param("id") Long id);


    @Query("SELECT p FROM ServicePackageEntity p LEFT JOIN FETCH p.includedExtraServices WHERE p.packageId IN :ids")
    List<ServicePackageEntity> findByPackageIdInWithExtraServices(@Param("ids") List<Long> ids);

    List<ServicePackageEntity> findByActiveTrue();

    @Query("""
        SELECT CASE WHEN COUNT(sp) > 0 THEN TRUE ELSE FALSE END
        FROM ServicePackageEntity sp
        WHERE sp.name = :name
        AND sp.typeServicePackage.businessProfile.userId = :userId
    """)
    boolean existsByNameAndUserId(@Param("name") String name, @Param("userId") Long userId);


    @Query("""
        SELECT CASE WHEN COUNT(sp) > 0 THEN TRUE ELSE FALSE END
        FROM ServicePackageEntity sp
        WHERE sp.name = :name
        AND sp.typeServicePackage.businessProfile.userId = :userId
        AND sp.packageId <> :packageId
    """)
    boolean existsByNameAndUserIdAndPackageIdNot(
            @Param("name") String name,
            @Param("userId") Long userId,
            @Param("packageId") Long packageId
    );

//    @Query("""
//        SELECT new com.fotonhanh.model.servicePackage.PackageStatDTO( sp.packageId,
//            sp.name,
//            sp.category.name,
//            COUNT(b.bookingId),
//            COALESCE(SUM(b.totalPrice), 0L),
//            COUNT(CASE WHEN b.status = 4 THEN b.bookingId ELSE NULL END)
//        )
//        FROM ServicePackageEntity sp
//        LEFT JOIN sp.bookings b
//        WHERE (:categoryId IS NULL OR sp.category.id = :categoryId)
//          AND (:searchKeyword IS NULL OR LOWER(sp.name) LIKE CONCAT('%', LOWER(:searchKeyword), '%'))
//        GROUP BY sp.packageId, sp.name, sp.category.name
//        ORDER BY COUNT(b.bookingId) DESC
//    """)
//    Page<PackageStatDTO> getPackagePerformanceStats(
//            @Param("categoryId") Long categoryId,
//            @Param("searchKeyword") String searchKeyword,
//            Pageable pageable);

    @Query("""
        SELECT new com.fotonhanh.model.servicePackage.PackageStatDTO(
            sp.category.id, 
            sp.category.name,
            COUNT(sp.packageId),
            CAST(COALESCE(SUM(b.totalPrice), 0) AS long)
        )
        FROM ServicePackageEntity sp
        LEFT JOIN sp.bookings b
        GROUP BY sp.category.id, sp.category.name
        ORDER BY COUNT(sp.packageId) DESC 
    """)
    List<PackageStatDTO> getStatsByCategories();

    @Query("""
        SELECT new com.fotonhanh.model.servicePackage.PackageStatDTO(
            sp.packageId, 
            sp.name, 
            sp.category.name,
            COUNT(b.bookingId),
            CAST(COALESCE(SUM(b.totalPrice), 0) AS long),
            COUNT(CASE WHEN b.status = 3 THEN b.bookingId ELSE NULL END)
        )
        FROM ServicePackageEntity sp
        LEFT JOIN sp.bookings b
        WHERE (:categoryId IS NULL OR sp.category.id = :categoryId)
          AND (:searchKeyword IS NULL OR LOWER(sp.name) LIKE CONCAT('%', LOWER(:searchKeyword), '%'))
          AND (:status IS NULL OR b.status = :status)
        GROUP BY sp.packageId, sp.name, sp.category.name
        ORDER BY 
            CASE WHEN :sortField = 'bookings' THEN COUNT(b.bookingId) END DESC,
            sp.packageId ASC
    """)
    Page<PackageStatDTO> getPackagePerformanceStats(
            @Param("categoryId") Long categoryId,
            @Param("status") Integer status,
            @Param("searchKeyword") String searchKeyword,
            @Param("sortField") String sortField,
            Pageable pageable);


    // Thống kê theo ngày
    @Query(value = """
    SELECT 
        DATE_FORMAT(b.start_schedule_date, '%Y-%m-%d') AS timePeriod,
        CAST(COUNT(b.booking_id) AS SIGNED) AS bookingCount,
        CAST(COALESCE(SUM(b.total_price), 0) AS SIGNED) AS totalRevenue
    FROM bookings b
    WHERE b.start_schedule_date >= :startDate
      AND b.start_schedule_date <= :endDate
    GROUP BY DATE_FORMAT(b.start_schedule_date, '%Y-%m-%d')
    ORDER BY timePeriod
    """, nativeQuery = true)
    List<TimeBasedStatDTO> getTimeSeriesStatsDaily(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

    // Thống kê theo tháng
    @Query(value = """
    SELECT 
        DATE_FORMAT(b.start_schedule_date, '%Y-%m') AS timePeriod,
        CAST(COUNT(b.booking_id) AS SIGNED) AS bookingCount,
        CAST(COALESCE(SUM(b.total_price), 0) AS SIGNED) AS totalRevenue
    FROM bookings b
    WHERE b.start_schedule_date >= :startDate
      AND b.start_schedule_date <= :endDate
    GROUP BY DATE_FORMAT(b.start_schedule_date, '%Y-%m')
    ORDER BY timePeriod
    """, nativeQuery = true)
    List<TimeBasedStatDTO> getTimeSeriesStatsMonthly(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

    // Thống kê theo năm
    @Query(value = """
    SELECT 
        DATE_FORMAT(b.start_schedule_date, '%Y') AS timePeriod,
        CAST(COUNT(b.booking_id) AS SIGNED) AS bookingCount,
        CAST(COALESCE(SUM(b.total_price), 0) AS SIGNED) AS totalRevenue
    FROM bookings b
    WHERE b.start_schedule_date >= :startDate
      AND b.start_schedule_date <= :endDate
    GROUP BY DATE_FORMAT(b.start_schedule_date, '%Y')
    ORDER BY timePeriod
    """, nativeQuery = true)
    List<TimeBasedStatDTO> getTimeSeriesStatsYearly(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

    @Query("""
    SELECT sp.packageId, 
           COALESCE(ROUND(AVG(r.rating), 1), 0.0), 
           COUNT(r)
    FROM ServicePackageEntity sp
    LEFT JOIN sp.bookings b
    LEFT JOIN b.review r
    WHERE sp.packageId IN :packageIds
    GROUP BY sp.packageId
    """)
    List<Object[]> findRatingStatsByPackageIds(@Param("packageIds") List<Long> packageIds);

    @Query("""
    SELECT sp.packageId, 
           COALESCE((
               SELECT COUNT(b)
               FROM BookingEntity b
               WHERE b.servicePackage.packageId = sp.packageId
                 AND b.businessProfile.userId = :studioId
                 AND b.status = 3
           ), 0) AS bookingCount
    FROM ServicePackageEntity sp
    WHERE sp.packageId IN :packageIds
    GROUP BY sp.packageId
    """)
    List<Object[]> findBookingCountByPackageIds(
            @Param("packageIds") List<Long> packageIds,
            @Param("studioId") Long studioId
    );

    @Query("""
    SELECT sp
    FROM ServicePackageEntity sp
    JOIN FETCH sp.typeServicePackage tsp
    JOIN FETCH tsp.businessProfile bp
    WHERE sp.approvalStatus = 'PENDING'
    ORDER BY sp.createdAt ASC
""")
    Page<ServicePackageEntity> findPendingPackages(Pageable pageable);

    @Query("""
    SELECT COUNT(sp)
    FROM ServicePackageEntity sp
    WHERE sp.approvalStatus = 'PENDING'
""")
    Long countPendingPackages();
}