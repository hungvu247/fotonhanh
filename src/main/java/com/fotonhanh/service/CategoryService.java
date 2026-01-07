package com.fotonhanh.service;

import com.fotonhanh.entity.CategoryEntity;
import com.fotonhanh.model.CategoryServiceDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface CategoryService {
    CategoryEntity createCategory(CategoryServiceDTO category, MultipartFile file) throws IOException;
    CategoryEntity updateCategory(CategoryServiceDTO category,MultipartFile file) throws IOException;
    CategoryEntity deleteCategory(Long  categoryId);
    CategoryEntity getCategoryById(Long id);
    List<CategoryServiceDTO> getCategories();
}
