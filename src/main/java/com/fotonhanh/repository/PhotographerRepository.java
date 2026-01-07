package com.fotonhanh.repository;

import com.fotonhanh.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param; // ✅ đúng package của Spring Data
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhotographerRepository extends JpaRepository<UserEntity, Long> , JpaSpecificationExecutor<UserEntity> { // ✅ thêm extends

    @Query("""
        SELECT DISTINCT u
        FROM UserEntity u
        JOIN u.roles r
        LEFT JOIN FETCH u.businessProfile bp
        LEFT JOIN FETCH bp.images img
        WHERE r.name = 'ROLE_PHOTOGRAPHER'
          AND (:keyword IS NULL 
               OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(bp.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(bp.province) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    List<UserEntity> searchPhotographers(@Param("keyword") String keyword, Pageable pageable);
    @Query("""
        SELECT COUNT(DISTINCT u)
        FROM UserEntity u
        JOIN u.roles r
        LEFT JOIN u.businessProfile bp
        WHERE r.name = 'PHOTOGRAPHER'
          AND (:keyword IS NULL 
               OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(bp.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(bp.province) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    long countPhotographers(@Param("keyword") String keyword);

    // Trong file UserRepository.java hoặc PhotographerRepository.java

    @Query("""
    SELECT u FROM UserEntity u
    JOIN u.roles r
    JOIN u.businessProfile bp
    WHERE r.name = :roleName
    ORDER BY bp.ratingAvg DESC, SIZE(bp.reviews) DESC
""")
    Page<UserEntity> findTopRatedPhotographers(
            @Param("roleName") String roleName,
            Pageable pageable
    );

}
