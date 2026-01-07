package com.fotonhanh.service;

import com.fotonhanh.entity.CategoryNewEntity;
import com.fotonhanh.model.news.CategoryNewDto;
import com.fotonhanh.repository.CategoryNewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CategoryNewService {

    private final CategoryNewRepository categoryNewRepository;

    @Transactional(readOnly = true)
    public List<CategoryNewDto> getAllCategories(String keyword, Boolean active) {
        return categoryNewRepository.searchCategories(keyword, active).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryNewDto getCategoryById(Long id) {
        CategoryNewEntity entity = categoryNewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));
        return convertToDto(entity);
    }

    @Transactional(readOnly = true)
    public CategoryNewDto getCategoryBySlug(String slug) {
        CategoryNewEntity entity = categoryNewRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với slug: " + slug));
        return convertToDto(entity);
    }

    @Transactional
    public CategoryNewDto createCategory(CategoryNewDto dto) {
        if (categoryNewRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Danh mục đã tồn tại với tên: " + dto.getName());
        }

        if (dto.getSlug() != null && categoryNewRepository.existsBySlug(dto.getSlug())) {
            throw new RuntimeException("Slug đã tồn tại: " + dto.getSlug());
        }

        CategoryNewEntity entity = new CategoryNewEntity();
        entity.setName(dto.getName());
        entity.setSlug(dto.getSlug());
        entity.setDescription(dto.getDescription());
        entity.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);
        entity.setActive(dto.getActive() != null ? dto.getActive() : true);

        return convertToDto(categoryNewRepository.save(entity));
    }

    @Transactional
    public CategoryNewDto updateCategory(Long id, CategoryNewDto dto) {
        CategoryNewEntity entity = categoryNewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));

        entity.setName(dto.getName());
        entity.setSlug(dto.getSlug());
        entity.setDescription(dto.getDescription());
        entity.setDisplayOrder(dto.getDisplayOrder());
        entity.setActive(dto.getActive());

        return convertToDto(categoryNewRepository.save(entity));
    }

    @Transactional
    public void deleteCategory(Long id) {
        CategoryNewEntity entity = categoryNewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));

        if (!entity.getNewsList().isEmpty()) {
            throw new RuntimeException("Không thể xóa danh mục đang có tin tức");
        }

        categoryNewRepository.deleteById(id);
    }

    private CategoryNewDto convertToDto(CategoryNewEntity entity) {
        return CategoryNewDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .slug(entity.getSlug())
                .description(entity.getDescription())
                .displayOrder(entity.getDisplayOrder())
                .active(entity.getActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .newsCount((long) entity.getNewsList().size())
                .build();
    }
}