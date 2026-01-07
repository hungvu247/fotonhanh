package com.fotonhanh.repository;

import com.fotonhanh.constant.ApplicationStatus;
import com.fotonhanh.entity.VerificationApplicationEntity;
import com.fotonhanh.constant.RoleType;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VerificationApplicationRepository extends JpaRepository<VerificationApplicationEntity, Long> {
    List<VerificationApplicationEntity> findByStatus(ApplicationStatus status);
    List<VerificationApplicationEntity> findByStatus(ApplicationStatus status, Sort sort);
    Optional<VerificationApplicationEntity>
    findByUserIdAndStatus(Long userId, Integer status);

    Optional<VerificationApplicationEntity> findByUserId(Long userId);

    List<VerificationApplicationEntity> findAllByUserId(Long userId);

    List<VerificationApplicationEntity> findAllByUserIdAndStatus(Long userId, ApplicationStatus status);

    List<VerificationApplicationEntity> findAllByUserIdAndCreatedAtBetween(Long userId, LocalDateTime start, LocalDateTime end);

    List<VerificationApplicationEntity> findAllByUserIdAndStatusAndCreatedAtBetween(Long userId, ApplicationStatus status, LocalDateTime start, LocalDateTime end);

    List<VerificationApplicationEntity> findAllByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Sort sort);
    List<VerificationApplicationEntity> findAllByStatusAndCreatedAtBetween(ApplicationStatus status, LocalDateTime start, LocalDateTime end, Sort sort);

    @Query(
            "SELECT a " +
                    "FROM VerificationApplicationEntity a " +
                    "LEFT JOIN FETCH a.files " +
                    "WHERE a.id = :id"
    )
    Optional<VerificationApplicationEntity> findByIdWithFiles(@Param("id") Long id);

    // --- NHÓM 2: DÀNH CHO USER THƯỜNG (Personal Search - Có UserId) ---
    // 1. Chỉ lấy của user
    List<VerificationApplicationEntity> findAllByUserId(Long userId, Sort sort);

    // 2. Lấy của user + lọc Status
    List<VerificationApplicationEntity> findAllByUserIdAndStatus(Long userId, Integer status, Sort sort);

    // 3. Lấy của user + lọc Ngày
    List<VerificationApplicationEntity> findAllByUserIdAndCreatedAtBetween(Long userId, LocalDateTime start, LocalDateTime end, Sort sort);

    // 4. Lấy của user + lọc Status + lọc Ngày
    List<VerificationApplicationEntity> findAllByUserIdAndStatusAndCreatedAtBetween(Long userId, Integer status, LocalDateTime start, LocalDateTime end, Sort sort);

    @Query(value = "SELECT * FROM verification_applications WHERE user_id = :uid", nativeQuery = true)
    List<VerificationApplicationEntity> findMyCustomList(@Param("uid") Long userId);
    

 }
