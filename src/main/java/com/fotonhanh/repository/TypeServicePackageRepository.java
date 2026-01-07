package com.fotonhanh.repository;

import com.fotonhanh.entity.TypeServicePackageEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TypeServicePackageRepository extends JpaRepository<TypeServicePackageEntity, Long> {


    List<TypeServicePackageEntity> findByBusinessProfile_UserId(Long userId);
    boolean existsByNameAndBusinessProfile_UserId(String name, Long userId);


    boolean existsByNameAndBusinessProfile_UserIdAndTypeIdNot(String name, Long userId, Long typeId);
    @Query("""
    SELECT CASE WHEN COUNT(b) > 0 THEN TRUE ELSE FALSE END
    FROM BookingEntity b
    WHERE b.servicePackage.typeServicePackage.typeId = :typeId
""")
    boolean hasBookingsByTypeId(@Param("typeId") Long typeId);

    @Query("""
    SELECT COUNT(sp)
    FROM ServicePackageEntity sp
    WHERE sp.typeServicePackage.typeId = :typeId
""")
    long countServicePackagesByTypeId(@Param("typeId") Long typeId);
}