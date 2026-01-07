package com.fotonhanh.repository;

import com.fotonhanh.entity.ServiceCartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ServiceCartRepository extends JpaRepository<ServiceCartEntity, Long> {
    ServiceCartEntity getFirstById(Long id);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM service_carts WHERE id = :id", nativeQuery = true)
    void deleteByIdNative(@Param("id") Long id);

    @Query(value = "select s  from ServiceCartEntity s where s.servicePackage.packageId = :serviceId")
    ServiceCartEntity getFirstByServicePackageId(@Param("serviceId") Long serviceId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM service_carts WHERE cart_id = :cartId and  package_id = :serviceId", nativeQuery = true)
    void deleteCheckoutQR(@Param("cartId") Long cartId, @Param("serviceId") Long serviceId);


    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("DELETE FROM ServiceCartEntity s WHERE s.id IN :ids")
    void deleteServiceCartsByIds(@Param("ids") List<Long> ids);
}
