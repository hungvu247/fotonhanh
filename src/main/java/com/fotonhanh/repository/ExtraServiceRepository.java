package com.fotonhanh.repository;

import com.fotonhanh.entity.ExtraServiceEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ExtraServiceRepository extends JpaRepository<ExtraServiceEntity, Long> {

    List<ExtraServiceEntity> findByBusinessProfile_UserId(Long userId);
    Set<ExtraServiceEntity> findByExtraServiceIdIn(List<Long> ids);
    @Query("""
    SELECT CASE WHEN COUNT(sp) > 0 THEN TRUE ELSE FALSE END
    FROM ServicePackageEntity sp
    JOIN sp.includedExtraServices es
    WHERE es.extraServiceId = :extraServiceId
    AND sp.active = true
""")
    boolean isUsedInActiveServicePackages(@Param("extraServiceId") Long extraServiceId);

    @Query("""
    SELECT sp.name
    FROM ServicePackageEntity sp
    JOIN sp.includedExtraServices es
    WHERE es.extraServiceId = :extraServiceId
    AND sp.active = true
""")
    List<String> findActiveServicePackageNamesUsingExtraService(@Param("extraServiceId") Long extraServiceId);
}
