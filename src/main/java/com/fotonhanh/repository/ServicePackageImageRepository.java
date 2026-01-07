package com.fotonhanh.repository;

import com.fotonhanh.entity.ServicePackageImageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicePackageImageRepository extends JpaRepository<ServicePackageImageEntity, Integer> {


    List<ServicePackageImageEntity> findByServicePackage_PackageId(Long packageId);
    List<ServicePackageImageEntity> findByServicePackage_PackageIdIn(List<Long> packageIds);
}