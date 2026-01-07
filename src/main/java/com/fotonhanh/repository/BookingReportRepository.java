package com.fotonhanh.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface BookingReportRepository extends Repository<com.fotonhanh.entity.BookingEntity, Long> {

    @Query(value = """
    SELECT 
        b.business_profile_id      AS businessProfileId,
        bp.name                    AS businessProfileName,
        COUNT(*)                   AS totalBookings,
        SUM(CASE WHEN b.status = 0 THEN 1 ELSE 0 END) AS pending,
        SUM(CASE WHEN b.status = 1 THEN 1 ELSE 0 END) AS confirmed,
        SUM(CASE WHEN b.status = 2 THEN 1 ELSE 0 END) AS canceled,
        SUM(CASE WHEN b.status = 3 THEN 1 ELSE 0 END) AS completed,
        SUM(CASE WHEN b.status = 4 THEN 1 ELSE 0 END) AS rejected,
        MIN(b.start_schedule_date) AS firstSchedule,
        MAX(b.end_schedule_date)   AS lastSchedule,
        SUM(COALESCE(sp.price, 0)) AS totalRevenue,
        SUM(CASE WHEN b.status = 3 THEN COALESCE(sp.price, 0) ELSE 0 END) AS completedRevenue,
        SUM(CASE WHEN b.status = 5 THEN 1 ELSE 0 END) AS shootDone,
        SUM(CASE WHEN b.status = 6 THEN 1 ELSE 0 END) AS waitPayFull
    FROM bookings b
    JOIN business_profiles bp ON bp.user_id = b.business_profile_id
    JOIN service_packages sp ON b.package_id = sp.package_id 
    WHERE 
        (:fromDate IS NULL OR b.start_schedule_date >= :fromDate)
    AND (:toDate   IS NULL OR b.start_schedule_date <  :toDate)
    AND (COALESCE(:statuses)        IS NULL OR b.status IN (:statuses))
    AND (COALESCE(:paymentStatuses) IS NULL OR b.payment_status IN (:paymentStatuses))
    AND (COALESCE(:typesOfRequest)  IS NULL OR b.type_of_request IN (:typesOfRequest))
    AND (COALESCE(:bpIds)           IS NULL OR b.business_profile_id IN (:bpIds))
    GROUP BY b.business_profile_id, bp.name
    ORDER BY totalBookings DESC
    """, nativeQuery = true)
    List<Object[]> rawReportByBusinessProfile(
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            @Param("statuses") List<Integer> statuses,
            @Param("paymentStatuses") List<Integer> paymentStatuses,
            @Param("typesOfRequest") List<Integer> typesOfRequest,
            @Param("bpIds") List<Long> bpIds
    );

    @Query(value = """
    SELECT 
        DATE(b.start_schedule_date) AS day,
        COUNT(*)                    AS totalBookings,
        SUM(CASE WHEN b.status = 0 THEN 1 ELSE 0 END) AS pending,
        SUM(CASE WHEN b.status = 1 THEN 1 ELSE 0 END) AS confirmed,
        SUM(CASE WHEN b.status = 2 THEN 1 ELSE 0 END) AS canceled,
        SUM(CASE WHEN b.status = 3 THEN 1 ELSE 0 END) AS completed,
        SUM(CASE WHEN b.status = 4 THEN 1 ELSE 0 END) AS rejected,
        SUM(COALESCE(sp.price, 0)) AS totalRevenue,
        SUM(CASE WHEN b.status = 3 THEN COALESCE(sp.price, 0) ELSE 0 END) AS completedRevenue,
        SUM(CASE WHEN b.status = 5 THEN 1 ELSE 0 END) AS shootDone,
        SUM(CASE WHEN b.status = 6 THEN 1 ELSE 0 END) AS waitPayFull
    FROM bookings b
    JOIN service_packages sp ON b.package_id = sp.package_id 
    WHERE 
        (:fromDate IS NULL OR b.start_schedule_date >= :fromDate)
    AND (:toDate   IS NULL OR b.start_schedule_date <  :toDate)
    AND (COALESCE(:statuses)        IS NULL OR b.status IN (:statuses))
    AND (COALESCE(:paymentStatuses) IS NULL OR b.payment_status IN (:paymentStatuses))
    AND (COALESCE(:typesOfRequest)  IS NULL OR b.type_of_request IN (:typesOfRequest))
    AND (COALESCE(:bpIds)           IS NULL OR b.business_profile_id IN (:bpIds))
    GROUP BY DATE(b.start_schedule_date)
    ORDER BY day ASC
    """, nativeQuery = true)
    List<Object[]> rawReportByDay(
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            @Param("statuses") List<Integer> statuses,
            @Param("paymentStatuses") List<Integer> paymentStatuses,
            @Param("typesOfRequest") List<Integer> typesOfRequest,
            @Param("bpIds") List<Long> bpIds
    );

    @Query(value = """
        SELECT
            b.booking_id          AS bookingId,
            c.full_name           AS customerName,
            sp.name               AS servicePackageName,
            tsp.name              AS servicePackageTypeName,
            b.created_at          AS bookingCreatedAt,
            b.start_schedule_date AS scheduleStartDate,
            b.status              AS status,
            sp.price              AS totalPrice
        FROM bookings b
        JOIN users c ON b.customer_id = c.id
        JOIN service_packages sp ON b.package_id = sp.package_id 
        JOIN type_service_packages tsp ON sp.type_id = tsp.type_id
        WHERE
            b.business_profile_id = :bpId
        AND DATE(b.start_schedule_date) = :targetDate
      
        AND (:fromDate IS NULL OR b.start_schedule_date >= :fromDate)
        AND (:toDate   IS NULL OR b.start_schedule_date <  :toDate)
        AND (COALESCE(:statuses) IS NULL OR b.status IN (:statuses))
        AND (COALESCE(:paymentStatuses) IS NULL OR b.payment_status IN (:paymentStatuses))
        ORDER BY b.start_schedule_date ASC
    """, nativeQuery = true)
    List<Map<String, Object>> findDetailedBookingsByDay(
            @Param("bpId") Long bpId,
            @Param("targetDate") String targetDate,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            @Param("statuses") List<Integer> statuses,
            @Param("paymentStatuses") List<Integer> paymentStatuses
    );

//lay khach hang than thiet
    @Query(value = """
        SELECT
            b.customer_id   AS customerId,
            c.full_name     AS customerName,
            COUNT(b.booking_id) AS bookingCount,
            SUM(sp.price)   AS totalRevenue
        FROM bookings b
        JOIN users c ON b.customer_id = c.id
        JOIN service_packages sp ON b.package_id = sp.package_id 
        WHERE
            b.business_profile_id = :bpId
        AND b.status = 3 
        
        AND (:fromDate IS NULL OR b.created_at >= :fromDate)
        AND (:toDate   IS NULL OR b.created_at <  :toDate)
        GROUP BY b.customer_id, c.full_name
        ORDER BY bookingCount DESC, totalRevenue DESC 
        LIMIT 5 -- Lấy top 5
    """, nativeQuery = true)
    List<Map<String, Object>> findTopLoyalCustomers(
            @Param("bpId") Long businessProfileId,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate
    );
}
