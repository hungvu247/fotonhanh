package com.fotonhanh.service;

import com.fotonhanh.constant.NewsStatus;
import com.fotonhanh.entity.CategoryNewEntity;
import com.fotonhanh.entity.NewsEntity;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.news.NewsDto;
import com.fotonhanh.model.news.SearchNewsDto;
import com.fotonhanh.repository.CategoryNewRepository;
import com.fotonhanh.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class NewsService {

    private final NewsRepository newsRepository;
    private final CategoryNewRepository categoryNewRepository;

    @Transactional(readOnly = true)
    public Page<NewsDto> searchNews(SearchNewsDto filter, Pageable pageable) {
        NewsStatus status = null;
        if (filter.getStatus() != null) {
            status =NewsStatus.valueOf(filter.getStatus());
        }

        return newsRepository.searchNews(
                filter.getKeyword(),
                filter.getCategoryId(),
                filter.getPublished(),
                filter.getFeatured(),
                status,
                filter.getFromDate(),
                filter.getToDate(),
                filter.getAuthor(),
                filter.getMinViewCount(),
                filter.getTag(),
                pageable
        ).map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public NewsDto getNewsById(Long id) {
        NewsEntity entity = newsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tin tức với ID: " + id));
        return convertToDto(entity);
    }

    @Transactional(readOnly = true)
    public NewsDto getNewsBySlug(String slug) {
        NewsEntity entity = newsRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tin tức với slug: " + slug));
        return convertToDto(entity);
    }

    @Transactional
    public NewsDto createNews(NewsDto dto) {
        CategoryNewEntity category = categoryNewRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + dto.getCategoryId()));

        if (dto.getSlug() != null && newsRepository.existsBySlug(dto.getSlug())) {
            throw new RuntimeException("Slug đã tồn tại: " + dto.getSlug());
        }

        NewsEntity entity = new NewsEntity();
        entity.setTitle(dto.getTitle());
        entity.setSlug(dto.getSlug());
        entity.setSummary(dto.getSummary());
        entity.setContent(dto.getContent());
        entity.setAuthor(dto.getAuthor());
        entity.setThumbnailUrl(dto.getThumbnailUrl());
        entity.setTags(dto.getTags());
        entity.setPublished(dto.getPublished() != null ? dto.getPublished() : false);
        entity.setFeatured(dto.getFeatured() != null ? dto.getFeatured() : false);
        entity.setViewCount(0L);
        entity.setCategory(category);

        if (dto.getStatus() != null) {
            entity.setStatus(NewsStatus.valueOf(dto.getStatus()));
        }

        if (dto.getPublished() && dto.getPublishedAt() == null) {
            entity.setPublishedAt(new Date());
        }

        entity.setMetaTitle(dto.getMetaTitle());
        entity.setMetaDescription(dto.getMetaDescription());
        entity.setMetaKeywords(dto.getMetaKeywords());

        return convertToDto(newsRepository.save(entity));
    }

    @Transactional
    public NewsDto updateNews(Long id, NewsDto dto) {
        NewsEntity entity = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tin tức với ID: " + id));

        CategoryNewEntity category = categoryNewRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + dto.getCategoryId()));

        entity.setTitle(dto.getTitle());
        entity.setSlug(dto.getSlug());
        entity.setSummary(dto.getSummary());
        entity.setContent(dto.getContent());
        entity.setAuthor(dto.getAuthor());
        entity.setThumbnailUrl(dto.getThumbnailUrl());
        entity.setTags(dto.getTags());
        entity.setPublished(dto.getPublished());
        entity.setFeatured(dto.getFeatured());
        entity.setCategory(category);

        if (dto.getStatus() != null) {
            entity.setStatus(NewsStatus.valueOf(dto.getStatus()));
        }

        if (dto.getPublished() && entity.getPublishedAt() == null) {
            entity.setPublishedAt(new Date());
        }

        entity.setMetaTitle(dto.getMetaTitle());
        entity.setMetaDescription(dto.getMetaDescription());
        entity.setMetaKeywords(dto.getMetaKeywords());

        return convertToDto(newsRepository.save(entity));
    }

    @Transactional
    public void deleteNews(Long id) {
        if (!newsRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy tin tức với ID: " + id);
        }
        newsRepository.deleteById(id);
    }

    @Transactional
    public void incrementViewCount(Long id) {
        newsRepository.incrementViewCount(id);
    }

    @Transactional(readOnly = true)
    public Page<NewsDto> getFeaturedNews(Pageable pageable) {
        return newsRepository.findByPublishedAndFeaturedOrderByPublishedAtDesc(true, true, pageable)
                .map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public Page<NewsDto> getMostViewedNews(Pageable pageable) {
        return newsRepository.findMostViewed(pageable)
                .map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public Page<NewsDto> getNewsByTag(String tag, Pageable pageable) {
        return newsRepository.findByTag(tag, pageable)
                .map(this::convertToDto);
    }

    private NewsDto convertToDto(NewsEntity entity) {
        return NewsDto.builder()
                .newsId(entity.getNewsId())
                .categoryId(entity.getCategory().getId())
                .categoryName(entity.getCategory().getName())
                .title(entity.getTitle())
                .slug(entity.getSlug())
                .summary(entity.getSummary())
                .content(entity.getContent())
                .author(entity.getAuthor())
                .thumbnailUrl(entity.getThumbnailUrl())
                .tags(entity.getTags())
                .viewCount(entity.getViewCount())
                .published(entity.getPublished())
                .publishedAt(entity.getPublishedAt())
                .featured(entity.getFeatured())
                .status(entity.getStatus().name())
                .metaTitle(entity.getMetaTitle())
                .metaDescription(entity.getMetaDescription())
                .metaKeywords(entity.getMetaKeywords())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .build();
    }
}