package com.fotonhanh.repository;

import com.fotonhanh.entity.VoucherEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface VoucherRepository extends JpaRepository<VoucherEntity, Long>,
        JpaSpecificationExecutor<VoucherEntity> {
    Optional<VoucherEntity> findByCode(String code);

    boolean existsByCodeAndVoucherIdNot(String code, Long voucherId);

    boolean existsByCode(String code);

    VoucherEntity getFirstByVoucherId(Long id);

    List<VoucherEntity> getByCreatedByAdminAndStartDateBefore(Boolean createdByAdmin, Date startDate);

    List<VoucherEntity> getByCreatedByAndStartDateBefore(String createdBy, Date startDate);

    Set<VoucherEntity> getByVoucherIdIn(List<Long> ids);
}
