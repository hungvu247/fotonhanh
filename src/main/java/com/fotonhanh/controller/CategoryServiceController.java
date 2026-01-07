package com.fotonhanh.controller;

import com.fotonhanh.annotation.Permission;
import com.fotonhanh.constant.RoleType;
import com.fotonhanh.entity.CategoryEntity;
import com.fotonhanh.mapper.CategoryServiceMapper;
import com.fotonhanh.model.CategoryServiceDTO;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/category-service")
@RequiredArgsConstructor

public class CategoryServiceController {
    private final CategoryService categoryService;
    private final CategoryServiceMapper categoryServiceMapper;

    @Permission(roles = {RoleType.ROLE_ADMIN}, message = "Chỉ admin mới được call api này")
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultInfo<?> create(
            @RequestPart("request") CategoryServiceDTO request,
            @RequestPart("file") MultipartFile file) {
        try {
            CategoryEntity categoryEntity = categoryService.createCategory(request, file);
            return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(categoryEntity).build();
        } catch (Exception e) {
            return ResultInfo.builder()
                    .status(ResultInfo.RESULT_NOK)
                    .message("Failed to create category: " + e.getMessage())
                    .build();
        }
    }

    @Permission(roles = {RoleType.ROLE_ADMIN}, message = "Chỉ admin mới được call api này")

    @PutMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultInfo<?> updateCategory(
            @RequestPart("request") CategoryServiceDTO request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            // Service vẫn trả về Entity
            CategoryEntity categoryEntity = categoryService.updateCategory(request, file);
            CategoryServiceDTO responseDTO = categoryServiceMapper.toDTO(categoryEntity);

            return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(responseDTO).build();
        } catch (Exception e) {
            return ResultInfo.builder().status(ResultInfo.RESULT_NOK).message("Failed: " + e.getMessage()).build();
        }
    }

    @Permission(roles = {RoleType.ROLE_ADMIN}, message = "Chỉ admin mới được call api này")
    @DeleteMapping("/delete-category-service/{id}")
    public ResultInfo<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResultInfo.builder().status(ResultInfo.RESULT_OK).build();
        } catch (Exception e) {
            return ResultInfo.builder().status(ResultInfo.RESULT_NOK).message("Failed to delete category: " + e.getMessage()).build();
        }

    }

    @GetMapping
    public ResultInfo<?> getCategory() {
        try {
            List<CategoryServiceDTO> categoryServiceDTOS = categoryService.getCategories();
            return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(categoryServiceDTOS).build();
        } catch (Exception e) {
            return ResultInfo.builder().status(ResultInfo.RESULT_NOK).message("Failed to get category: " + e.getMessage()).build();
        }
    }
}
