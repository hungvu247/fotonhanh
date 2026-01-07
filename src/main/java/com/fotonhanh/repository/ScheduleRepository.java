package com.fotonhanh.repository;

import com.fotonhanh.entity.ScheduleEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.schedule.ScheduleProjection;
import com.fotonhanh.model.schedule.ScheduleResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends
        JpaRepository<ScheduleEntity, Long>,
        JpaSpecificationExecutor<ScheduleEntity> {


    @Query(value = """
        SELECT sc.weekly_schedule_id as id,
               sc.start_datetime as startDateTime,
               sc.end_datetime as endDateTime,
               sc.availableStatus as availableStatus,
               sc.createdAt as createdAt,
               sc.updatedAt as updatedAt
        FROM Schedules sc
        WHERE sc.service_package_id = :service_package_id
    """, nativeQuery = true)
    List<ScheduleResponseDTO> getAllByServicePackage(@Param("service_package_id") Long servicePackageId);

@Query(value = """
    -- PHẦN 1: Lấy lịch làm việc đã setup sẵn (Schedules)
    SELECT sc.weekly_schedule_id as id,
           sc.start_datetime as startDateTime,
           sc.end_datetime as endDateTime,
           sc.available_status as availableStatus,
           sc.created_at as createdAt,
           sc.updated_at as updatedAt
    FROM schedules sc
    WHERE sc.provider_id = :provider_id

    UNION ALL

    SELECT b.booking_id as id,
           b.start_schedule_date as startDateTime,
           b.end_schedule_date as endDateTime,
           3 as availableStatus, -- Đánh dấu là BẬN (màu đỏ)
           b.created_at as createdAt,
           b.updated_at as updatedAt
    FROM bookings b
    INNER JOIN business_profiles bp ON b.business_profile_id = bp.user_id
    INNER JOIN users u ON bp.user_id = u.id

    WHERE b.business_profile_id = :provider_id
      AND b.status IN (1, 3, 5, 6) 
      
""", nativeQuery = true)
List<ScheduleProjection> getAllByProvider(@Param("provider_id") Long providerId);

    @Query(value = """
SELECT sc.weekly_schedule_id as id,
           sc.start_datetime as startDateTime,
           sc.end_datetime as endDateTime,
           sc.available_status as availableStatus,
           sc.created_at as createdAt,
           sc.updated_at as updatedAt
    FROM schedules sc
    WHERE sc.provider_id = :provider_id

    UNION ALL

    SELECT b.booking_id as id,
           b.start_schedule_date as startDateTime,
           b.end_schedule_date as endDateTime,
           3 as availableStatus, -- Đánh dấu là BẬN (màu đỏ)
           b.created_at as createdAt,
           b.updated_at as updatedAt
    FROM bookings b
    INNER JOIN business_profiles bp ON b.business_profile_id = bp.user_id
    INNER JOIN users u ON bp.user_id = u.id
    INNER JOIN user_roles ur ON u.id = ur.user_id
    INNER JOIN roles r ON ur.role_id = r.id
    WHERE b.business_profile_id = :provider_id
      AND b.status IN (1, 3, 5, 6)
      AND r.name = 'ROLE_PHOTOGRAPHER'
""", nativeQuery = true)
    List<ScheduleProjection> getAllByProviderForStudio(@Param("provider_id") Long providerId);

    @Query("SELECT s " +
            "FROM ScheduleEntity s " +
            "WHERE s.businessProfileEntity.userId = :providerId " +
            "AND s.availableStatus = :status " +
            "AND s.startDateTime < :newEnd " +
            "AND s.endDateTime > :newStart")
    List<ScheduleEntity> findOverlappingSchedules(@Param("providerId") Long providerId,
                                                  @Param("status") int status,
                                                  @Param("newStart") Date newStart,
                                                  @Param("newEnd") Date newEnd);

    @Transactional
    @Modifying
    @Query(value = """
    UPDATE schedules SET available_status = :availableStatus WHERE weekly_schedule_id = :scheduleId
    """
    , nativeQuery = true)
    ScheduleEntity changeToAvailableStatus(@Param("scheduleId") Long scheduleId, @Param("status") int status);

    // Method để update availableStatus cho một scheduleId cụ thể
    @Modifying
    @Transactional
    @Query("UPDATE ScheduleEntity s SET s.availableStatus = :newStatus WHERE s.id = :scheduleId")
    int updateAvailableStatusById(@Param("scheduleId") Long scheduleId, @Param("newStatus") int newStatus);

    // Method để delete một scheduleId cụ thể (nếu cần cascade delete slots nếu có)
    @Modifying
    @Transactional
    @Query("DELETE FROM ScheduleEntity s WHERE s.id = :scheduleId")
    int deleteByScheduleId(@Param("scheduleId") Long scheduleId);

    // Optional: Method để fetch entity để check condition (nếu không dùng native query)
    Optional<ScheduleEntity> findById(Long scheduleId);

    @Query("SELECT s FROM ScheduleEntity s WHERE s.businessProfileEntity.userId = :providerId " +
            "AND DATE(s.startDateTime) = :date " +
            "AND s.id != :excludeId")
    List<ScheduleEntity> findOverlappingSlots(@Param("providerId") Long providerId,
                                              @Param("date") Date date,
                                              @Param("excludeId") Long excludeId);

    @Query("SELECT bp.user FROM ServicePackageEntity sp " +
            "JOIN sp.typeServicePackage tsp " +
            "JOIN tsp.businessProfile bp " +
            "WHERE sp.packageId = :packageId")
     UserEntity  findOwnerByPackageId(@Param("packageId") Long packageId);
}
