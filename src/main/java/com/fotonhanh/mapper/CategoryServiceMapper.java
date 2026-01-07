package com.fotonhanh.mapper;

import com.fotonhanh.entity.CategoryEntity;
import com.fotonhanh.model.CategoryServiceDTO;
import com.fotonhanh.service.CategoryService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
@Mapper(componentModel = "spring")
public interface CategoryServiceMapper {

    @Mapping(source = "url", target = "imageUrl")
    @Mapping(target = "services", ignore = true)
    CategoryEntity toEntity(CategoryServiceDTO category);

    /**
     * Chuyển từ Entity sang DTO (Dùng khi Get/Find)
     * Bạn sẽ cần hàm này cho các API getCategories
     */
    @Mapping(source = "imageUrl", target = "url")
    CategoryServiceDTO toDTO(CategoryEntity entity);
}
