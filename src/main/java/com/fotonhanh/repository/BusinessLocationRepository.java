package com.fotonhanh.repository;

import com.fotonhanh.entity.BusinessLocationEntity;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.UserEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessLocationRepository extends JpaRepository<BusinessLocationEntity, Long> {
    boolean existsByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressLineIgnoreCase(
            String province, String district, String ward, String addressLine);
    List<BusinessLocationEntity> findByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressLineIgnoreCase(
            String province, String district, String ward, String addressLine);
    @Modifying
    @Query("UPDATE BusinessLocationEntity b SET b.primaryAddress = false WHERE b.user.id = :userId AND b.id != :excludedLocationId")
    void unsetOtherPrimaryAddresses(@Param("userId") Long userId, @Param("excludedLocationId") Long excludedLocationId);

    Optional<BusinessLocationEntity> findByPhoneAndProvinceAndDistrictAndWardAndAddressLine(
            String phone,
            String province,
            String district,
            String ward,
            String addressLine
    );


    List<BusinessLocationEntity> findByPhoneAndProvinceAndDistrictAndWardAndAddressLineAndIdNot(
            String phone,
            String province,
            String district,
            String ward,
            String addressLine,
            Long id
    );


    List<BusinessLocationEntity> findByUser(UserEntity user);


    List<BusinessLocationEntity> findByBusinessProfile(BusinessProfileEntity businessProfile);

    Optional<BusinessLocationEntity> findByUserAndPrimaryAddressTrue(UserEntity user);


    Optional<BusinessLocationEntity> findByBusinessProfileAndPrimaryAddressTrue(BusinessProfileEntity businessProfile);
    List<BusinessLocationEntity> findByUser_IdOrderByPrimaryAddressDescUpdatedAtDesc(Long userId);
    List<BusinessLocationEntity> findByUser_IdInOrderByPrimaryAddressDescUpdatedAtDesc(List<Long> userIds);
}

