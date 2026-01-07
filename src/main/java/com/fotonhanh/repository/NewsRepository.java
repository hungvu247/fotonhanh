package com.fotonhanh.repository;

import com.fotonhanh.constant.NewsStatus;
import com.fotonhanh.entity.NewsEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface NewsRepository extends
        JpaRepository<NewsEntity, Long>,
        JpaSpecificationExecutor<NewsEntity> {

    Optional<NewsEntity> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("""
            SELECT n FROM NewsEntity n
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(n.summary) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:categoryId IS NULL OR n.category.id = :categoryId)
              AND (:published IS NULL OR n.published = :published)
              AND (:featured IS NULL OR n.featured = :featured)
              AND (:status IS NULL OR n.status = :status)
              AND (:fromDate IS NULL OR n.publishedAt >= :fromDate)
              AND (:toDate IS NULL OR n.publishedAt <= :toDate)
              AND (:author IS NULL OR :author = '' OR LOWER(n.author) LIKE LOWER(CONCAT('%', :author, '%')))
              AND (:minViewCount IS NULL OR n.viewCount >= :minViewCount)
              AND (:tag IS NULL OR :tag = '' OR LOWER(n.tags) LIKE LOWER(CONCAT('%', :tag, '%')))
            ORDER BY n.publishedAt DESC, n.createdAt DESC
            """)
    Page<NewsEntity> searchNews(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("published") Boolean published,
            @Param("featured") Boolean featured,
            @Param("status") NewsStatus status,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate,
            @Param("author") String author,
            @Param("minViewCount") Long minViewCount,
            @Param("tag") String tag,
            Pageable pageable
    );

    List<NewsEntity> findByCategoryIdAndPublishedOrderByPublishedAtDesc(Long categoryId, Boolean published);

    Page<NewsEntity> findByPublishedAndFeaturedOrderByPublishedAtDesc(Boolean published, Boolean featured, Pageable pageable);

    @Modifying
    @Query("UPDATE NewsEntity n SET n.viewCount = n.viewCount + 1 WHERE n.newsId = :id")
    void incrementViewCount(@Param("id") Long id);

    @Query("SELECT n FROM NewsEntity n WHERE n.published = true ORDER BY n.viewCount DESC")
    Page<NewsEntity> findMostViewed(Pageable pageable);

    @Query("SELECT n FROM NewsEntity n WHERE n.published = true AND n.category.id = :categoryId ORDER BY n.publishedAt DESC")
    Page<NewsEntity> findByCategoryIdPublic(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT n FROM NewsEntity n WHERE n.published = true AND LOWER(n.tags) LIKE LOWER(CONCAT('%', :tag, '%')) ORDER BY n.publishedAt DESC")
    Page<NewsEntity> findByTag(@Param("tag") String tag, Pageable pageable);
}