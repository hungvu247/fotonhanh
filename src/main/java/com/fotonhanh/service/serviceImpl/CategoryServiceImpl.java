package com.fotonhanh.service.serviceImpl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fotonhanh.entity.CategoryEntity;
import com.fotonhanh.mapper.CategoryServiceMapper;
import com.fotonhanh.model.CategoryServiceDTO;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.repository.CategoryRepository;
import com.fotonhanh.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final Cloudinary cloudinary;

    private final CategoryServiceMapper categoryServiceMapper;
    @Override
    public CategoryEntity createCategory(CategoryServiceDTO category, MultipartFile file) throws IOException {
        boolean checkExists = categoryRepository.existsByNameAndDescription(category.getName(), category.getDescription());
        if (checkExists) {
            throw new BusinessException("Trùng thông tin loại");
        }
        Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("folder", "category_service/" + category.getId()));

        String imageUrl = uploadResult.get("secure_url").toString();
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setName(category.getName());
        categoryEntity.setDescription(category.getDescription());
        categoryEntity.setImageUrl(imageUrl);
        categoryRepository.save(categoryEntity);
        return categoryEntity;
    }

    private boolean checkExist(CategoryEntity category) {
        return categoryRepository.existsByNameAndDescription(
                category.getName(),
                category.getDescription()
        );
    }

    @Override
    public CategoryEntity updateCategory(CategoryServiceDTO category, MultipartFile file) throws IOException {
        CategoryEntity categoryEntity = categoryRepository.findById(category.getId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy loại phù hợp"));

        if (file != null && !file.isEmpty()) {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap("folder", "category_service/" + category.getId()));

            String imageUrl = uploadResult.get("secure_url").toString();
            categoryEntity.setImageUrl(imageUrl);
        }

        if (category.getDescription() != null && !category.getDescription().isEmpty()) {
            categoryEntity.setDescription(category.getDescription());
        }

        if (category.getName() != null && !category.getName().isEmpty()) {
            categoryEntity.setName(category.getName());
        }

        return categoryRepository.save(categoryEntity);
    }

    @Override
    public CategoryEntity deleteCategory(Long categoryId) {
        CategoryEntity categoryEntity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy loại phù hợp"));
        if (categoryEntity.getImageUrl() != null && !categoryEntity.getImageUrl().isEmpty()) {
            try {
                String publicId = getPublicIdFromUrl(categoryEntity.getImageUrl());
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            } catch (Exception e) {
                System.err.println("Lỗi khi xóa ảnh trên Cloudinary: " + e.getMessage());
            }
        }
        try {
            categoryRepository.delete(categoryEntity);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Không thể xóa danh mục này vì đã có dịch vụ/sản phẩm sử dụng nó.");
        }

        return categoryEntity;
    }
    private String getPublicIdFromUrl(String url) {
        try {
            String urlWithoutExtension = url.substring(0, url.lastIndexOf("."));
            String pattern = "/upload/";
            int uploadIndex = urlWithoutExtension.indexOf(pattern);

            if (uploadIndex != -1) {
                String temp = urlWithoutExtension.substring(uploadIndex + pattern.length());
                if (temp.matches("^v\\d+/.*")) {
                    return temp.substring(temp.indexOf("/") + 1);
                }
                return temp;
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public CategoryEntity getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy danh mục với ID: " + id));
    }



    @Override
    public List<CategoryServiceDTO> getCategories() {
        List<CategoryEntity> categoryEntities = categoryRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        return categoryEntities.stream()
                .map(categoryServiceMapper::toDTO)
                .collect(Collectors.toList());
    }
}
