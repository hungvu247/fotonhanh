package com.fotonhanh.repository;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.statistic.ProvinceStatsProjection;
import com.fotonhanh.model.booking.SelectUserDto;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    Optional<UserEntity> findByEmail(String email);
     List<UserEntity> findByPhone(String phone);

    UserEntity getFirstByUsername(String username);

    UserEntity getFirstById(Long id);

    UserEntity getFirstByEmail(String email);
    Optional<UserEntity> findFirstByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
    @Query("SELECT u FROM UserEntity u JOIN u.businessProfile bp " +
            "WHERE u.fullName = :fullName " +
            "AND bp.address = :street " +
            "AND bp.district = :district " +
            "AND bp.province = :province " +
            "AND u.id <> :userId")
    Optional<UserEntity> findDuplicateUser(
            @Param("fullName") String fullName,
            @Param("street") String street,
            @Param("district") String district,
            @Param("province") String province,
            @Param("userId") Long userId
    );

    @Query("SELECT new com.fotonhanh.model.booking.SelectUserDto(u.id, u.username) " +
            "FROM UserEntity u " +
            "JOIN u.roles r " +
            "WHERE r.name IN :roleNames")
    List<SelectUserDto> getProvideServiceForSelect(@Param("roleNames") List<String> roleNames);


    @Modifying
    @Query("UPDATE UserEntity u SET u.phone = :phone WHERE u.id = :id")
    void updatePhoneDirectly(@Param("id") Long id, @Param("phone") String phone);

    // 2. Query thêm quyền (Role) - Dùng Native Query để chọc thẳng vào bảng phụ
    // LƯU Ý: Kiểm tra tên bảng "user_roles", cột "user_id", "role_id" trong DB của bạn xem có đúng không
    @Modifying
    @Query(value = "INSERT INTO user_roles (user_id, role_id) VALUES (:userId, :roleId)", nativeQuery = true)
    void addRoleDirectly(@Param("userId") Long userId, @Param("roleId") Long roleId);

    @Query("SELECT u FROM UserEntity u " +
            "WHERE u.createdBy IN (" +
            "    SELECT admin.username FROM UserEntity admin " +
            "    JOIN admin.roles r " +
            "    WHERE r.name = 'ROLE_ADMIN'" +
            ") " +
            "AND (:keyword IS NULL OR :keyword = '' OR " +
            "     LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "     LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "     LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<UserEntity> findUsersCreatedBySystemAdmin(@Param("keyword") String keyword, Pageable pageable);

    long count();

    @Query("""
    SELECT COUNT(DISTINCT u.id) 
    FROM UserEntity u 
    JOIN u.roles r 
    WHERE r.name IN ('ROLE_PHOTOGRAPHER', 'ROLE_STUDIO')
    """)
    long countBusinessUsers();

    long countByEnabledTrue();

    @Query("""
        SELECT bp.province as province, COUNT(bp.userId) as count 
        FROM BusinessProfileEntity bp 
        WHERE bp.province IS NOT NULL AND bp.province != '' 
        GROUP BY bp.province 
        ORDER BY count DESC
        """)
    List<ProvinceStatsProjection> countBusinessUsersByProvince();

    @Query("""
        SELECT bl.province as province, COUNT(DISTINCT bl.user) as count
        FROM BusinessLocationEntity bl
        WHERE bl.province IS NOT NULL AND bl.province != ''
        GROUP BY bl.province
        ORDER BY count DESC
        """)
    List<ProvinceStatsProjection> countUsersByLocationProvince();

    @Modifying
    @Query(value = "UPDATE users SET account_balance = :balance WHERE id = :id", nativeQuery = true)
    void updateBalanceNative(@Param("id") Long id, @Param("balance") String balance);

    @Query("""
        SELECT DISTINCT u
        FROM UserEntity u
        JOIN u.roles r
        WHERE r.name = :roleName
    """)
    List<UserEntity> findByRolesName(@Param("roleName") String roleName);
}