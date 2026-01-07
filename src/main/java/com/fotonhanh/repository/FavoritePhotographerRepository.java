package com.fotonhanh.repository;

import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.FavoritePhotographerEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.booking.BookingDto;
import com.fotonhanh.model.favoritePhotographer.FavoritePhotographerResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FavoritePhotographerRepository extends JpaRepository<FavoritePhotographerEntity, Long> {
    FavoritePhotographerEntity getFirstById(Long id);
    FavoritePhotographerEntity getFirstByCustomerAndBusinessProfile(UserEntity customer, BusinessProfileEntity businessProfile);

    @Query("SELECT new com.fotonhanh.model.favoritePhotographer.FavoritePhotographerResponseDto(" +
            "f.id, " +
            "bp.userId, " +
            "bp.name, " +
            "CASE " +
            "   WHEN r.name = 'ROLE_PHOTOGRAPHER' THEN 'Thợ ảnh' " +
            "   WHEN r.name = 'ROLE_STUDIO' THEN 'Tiệm ảnh' " +
            "   ELSE r.name " +
            "END, " +
            "f.createdAt, " +
            "f.createdBy) " +
            "FROM FavoritePhotographerEntity f " +
            "JOIN f.businessProfile bp " +
            "JOIN bp.user u " +
            "JOIN u.roles r " +
            "WHERE f.createdBy = :customerName " +
            "AND r.id <> 2 " +
            "AND r.name <> 'ROLE_USER' " +
            "AND (:keywords IS NULL OR bp.name LIKE CONCAT('%', :keywords, '%'))")
    Page<FavoritePhotographerResponseDto> searchFavoritePhotographers(
            @Param("keywords") String keywords,
            @Param("customerName") String customerName,
            Pageable pageable);



}
