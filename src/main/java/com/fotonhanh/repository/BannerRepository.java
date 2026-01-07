package com.fotonhanh.repository;

import com.fotonhanh.entity.BannerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface BannerRepository extends JpaRepository<BannerEntity, Long> {

    @Query("SELECT b FROM BannerEntity b " +
            "WHERE LOWER(b.placement) = LOWER(:placement) " +
            "AND LOWER(b.status) = LOWER(:status) " +
            "AND (:now IS NULL OR b.startAt IS NULL OR b.startAt <= :now) " +
            "AND (:now IS NULL OR b.endAt IS NULL OR b.endAt >= :now) " +
            "ORDER BY b.displayOrder ASC NULLS LAST, b.id ASC")
    List<BannerEntity> findActiveByPlacement(
            @Param("placement") String placement,
            @Param("status") String status,
            @Param("now") Date now
    );

    List<BannerEntity> findByPlacementIgnoreCaseOrderByDisplayOrderAsc(String placement);

    List<BannerEntity> findByStatusIgnoreCaseOrderByDisplayOrderAsc(String status);

    List<BannerEntity> findByActiveTrueAndStartAtBeforeAndEndAtAfterOrderByDisplayOrderAsc(Date startBefore, Date endAfter);

    List<BannerEntity> findByActiveTrueOrderByDisplayOrderAsc();
}
