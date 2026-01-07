package com.fotonhanh.repository;

import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.BusinessProfileImageEntity;
import com.fotonhanh.model.BusinessProfileCardDTO;
import com.fotonhanh.model.LocationDTO;
import com.fotonhanh.model.StudioBasicInfoProjection;
import com.fotonhanh.model.studio.StudioInformationDTO;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessProfileRepository extends JpaRepository<BusinessProfileEntity, Long>, JpaSpecificationExecutor<BusinessProfileEntity> {
    BusinessProfileEntity getFirstByUserId (Long userId);
    boolean existsByNameIgnoreCase(String name);
    Optional<BusinessProfileEntity> findFirstByUserId(Long userId);

    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByPhone(String phone);
    boolean existsByWebsiteIgnoreCase(String website);
    boolean existsByFacebookIgnoreCase(String facebook);
    boolean existsByInstagramIgnoreCase(String instagram);
    boolean existsByTiktokIgnoreCase(String tiktok);
    boolean existsByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressIgnoreCase(
            String province, String district, String ward, String address);
    @Query("""
     SELECT new com.fotonhanh.model.BusinessProfileCardDTO(
       s.userId, s.name, s.district, s.province, s.address, s.ratingAvg, s.isVerified
     )
     FROM BusinessProfileEntity s
     WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(s.district) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(s.province) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%'))
     """)
    Page<BusinessProfileCardDTO> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query(
            value = """
                    
                                        select bf.* from business_profiles bf
                    JOIN type_service_packages tsp ON bf.user_id = tsp.business_profile_id
                    JOIN service_packages sp ON sp.type_id = tsp.type_id    \s
                    where sp.package_id = :servicePackageId
                    """, nativeQuery = true
    )
    BusinessProfileEntity findByServicePackageId(@org.springframework.data.repository.query.Param("servicePackageId") Long servicePackageId);

    @Query("""
        SELECT bp FROM BusinessProfileEntity bp
        JOIN bp.user u
        JOIN u.roles r
        WHERE r.name = :roleName
    """)
    List<BusinessProfileEntity> findAllByUserRole(@Param("roleName") String roleName);
    Optional<BusinessProfileEntity> findByNameIgnoreCase(String name);


    Optional<BusinessProfileEntity> findByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressIgnoreCase(
            String province, String district, String ward, String address);



    @Query("""
    SELECT 
        bp.name AS studioName,
        COALESCE((
           SELECT COUNT(b2)
           FROM BookingEntity b2
           WHERE b2.businessProfile.userId = :studioId
           AND b2.status = 3
           ), 0L) AS numberOfBooking,
        COALESCE(COUNT(DISTINCT r.reviewId), 0L) AS numberOfReviews,
        MAX(CASE WHEN i.isPrimary = true AND LOWER(i.caption) = 'cover' THEN i.imageUrl END) AS imgCoverUrl,
        MAX(CASE WHEN LOWER(i.caption) = 'avatar' THEN i.imageUrl END) AS imgAvtUrl,
        bp.phone AS phoneNumber,
        u.email AS email,
        bp.facebook AS linkFacebook,
        bp.instagram AS linkInstagram,
        bp.website AS linkWebsite,
        bp.tiktok AS linkTiktok,
        COALESCE(ROUND(AVG(r.rating), 1), 0.0) AS rating,
        bp.isVerified AS isVerified
    FROM BusinessProfileEntity bp
    LEFT JOIN bp.user u
    LEFT JOIN bp.bookings b
    LEFT JOIN bp.reviews r
    LEFT JOIN bp.images i
    WHERE bp.userId = :studioId
    GROUP BY 
        bp.userId, 
        bp.name, 
        bp.phone, 
        bp.facebook, 
        bp.instagram, 
        bp.website, 
        bp.tiktok, 
        u.email, 
        bp.ratingAvg, 
        bp.isVerified
    """)
    Optional<StudioBasicInfoProjection> getStudioBasicInfo(@Param("studioId") Long studioId);

    @Query(
            value = """
        SELECT 
            TRIM(
                CONCAT_WS(', ',
                    NULLIF(TRIM(address_line), ''),
                    NULLIF(TRIM(ward), ''),
                    NULLIF(TRIM(district), ''),
                    NULLIF(TRIM(province), '')
                )
            ) AS fullAddress,
            primary_address AS isPrimary
        FROM business_locations
        WHERE user_id = :studioId 
           OR business_profile_id = :studioId
        ORDER BY primary_address DESC, id
        """,
            nativeQuery = true
    )
    List<LocationDTO> getLocationsByStudioId(@Param("studioId") Long studioId);


    @Query("""
        SELECT bp.province   as province,
               bp.district   as district,
               bp.ward       as ward,
               COUNT(bp.userId) as cnt
        FROM BusinessProfileEntity bp
        WHERE bp.province IS NOT NULL 
          AND bp.province != ''
          AND bp.status = true
        GROUP BY bp.province, bp.district, bp.ward
        ORDER BY cnt DESC
        """)
    List<LocationRawProjection> countPhotographersByLocation();

    interface LocationRawProjection {
        String getProvince();
        String getDistrict();
        String getWard();
        Long getCnt();
    }

    @Query("""
        SELECT COUNT(DISTINCT u.id) 
        FROM UserEntity u 
        JOIN u.businessProfile bp 
        WHERE (:province IS NULL OR bp.province LIKE CONCAT('%', :province, '%'))
          AND (:district IS NULL OR bp.district LIKE CONCAT('%', :district, '%'))
          AND (:ward IS NULL OR bp.ward LIKE CONCAT('%', :ward, '%'))
          AND u.enabled = true
        """)
    long countActivePhotographersInArea(
            @Param("province") String province,
            @Param("district") String district,
            @Param("ward") String ward);

    // 2. Tổng số photographer
    @Query("""
        SELECT COUNT(DISTINCT u.id) 
        FROM UserEntity u 
        JOIN u.businessProfile bp 
        WHERE (:province IS NULL OR bp.province LIKE CONCAT('%', :province, '%'))
          AND (:district IS NULL OR bp.district LIKE CONCAT('%', :district, '%'))
          AND (:ward IS NULL OR bp.ward LIKE CONCAT('%', :ward, '%'))
        """)
    long countTotalPhotographersInArea(
            @Param("province") String province,
            @Param("district") String district,
            @Param("ward") String ward);

    // 3. Tổng số người dùng (kể cả khách hàng, qua BusinessLocationEntity)
    @Query("""
        SELECT COUNT(DISTINCT bl.user.id)
        FROM BusinessLocationEntity bl
        WHERE (:province IS NULL OR bl.province LIKE CONCAT('%', :province, '%'))
          AND (:district IS NULL OR bl.district LIKE CONCAT('%', :district, '%'))
          AND (:ward IS NULL OR bl.ward LIKE CONCAT('%', :ward, '%'))
        """)
    long countTotalUsersInLocationArea(
            @Param("province") String province,
            @Param("district") String district,
            @Param("ward") String ward);

    // 4. Tổng số người dùng đang hoạt động (kể cả khách hàng, qua BusinessLocationEntity)
    @Query("""
        SELECT COUNT(DISTINCT bl.user.id)
        FROM BusinessLocationEntity bl
        WHERE bl.user.enabled = true
          AND (:province IS NULL OR bl.province LIKE CONCAT('%', :province, '%'))
          AND (:district IS NULL OR bl.district LIKE CONCAT('%', :district, '%'))
          AND (:ward IS NULL OR bl.ward LIKE CONCAT('%', :ward, '%'))
        """)
    long countActiveUsersInLocationArea(
            @Param("province") String province,
            @Param("district") String district,
            @Param("ward") String ward);
  }
