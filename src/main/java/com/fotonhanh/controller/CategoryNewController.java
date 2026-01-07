package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.news.CategoryNewDto;
import com.fotonhanh.service.CategoryNewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category-news")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CategoryNewController {

    private final CategoryNewService categoryNewService;

    @GetMapping
    public ResultInfo<?> getAllCategories(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean active) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(categoryNewService.getAllCategories(keyword, active))
                .message("OK")
                .build();
    }

    @GetMapping("/{id}")
    public ResultInfo<?> getCategoryById(@PathVariable Long id) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(categoryNewService.getCategoryById(id))
                .message("OK")
                .build();
    }

    @GetMapping("/slug/{slug}")
    public ResultInfo<?> getCategoryBySlug(@PathVariable String slug) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(categoryNewService.getCategoryBySlug(slug))
                .message("OK")
                .build();
    }

    @PostMapping
    public ResultInfo<?> createCategory(@Valid @RequestBody CategoryNewDto dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(categoryNewService.createCategory(dto))
                .message("Tạo danh mục thành công")
                .build();
    }

    @PutMapping("/{id}")
    public ResultInfo<?> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryNewDto dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(categoryNewService.updateCategory(id, dto))
                .message("Cập nhật danh mục thành công")
                .build();
    }

    @DeleteMapping("/{id}")
    public ResultInfo<?> deleteCategory(@PathVariable Long id) {
        categoryNewService.deleteCategory(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa danh mục thành công")
                .build();
    }
}