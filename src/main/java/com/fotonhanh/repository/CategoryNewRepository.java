package com.fotonhanh.repository;

import com.fotonhanh.entity.CategoryNewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryNewRepository extends JpaRepository<CategoryNewEntity, Long> {

    Optional<CategoryNewEntity> findBySlug(String slug);

    boolean existsByName(String name);

    boolean existsBySlug(String slug);

    List<CategoryNewEntity> findByActiveOrderByDisplayOrderAsc(Boolean active);

    @Query("""
            SELECT c FROM CategoryNewEntity c
            LEFT JOIN c.newsList n
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:active IS NULL OR c.active = :active)
            GROUP BY c.id
            ORDER BY c.displayOrder ASC
            """)
    List<CategoryNewEntity> searchCategories(@Param("keyword") String keyword,
                                             @Param("active") Boolean active);
}