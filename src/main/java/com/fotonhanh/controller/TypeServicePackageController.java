package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.typeServicePackage.TypeServicePackageDto;
import com.fotonhanh.service.TypeServicePackageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/type-service-package")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class TypeServicePackageController {

    private final TypeServicePackageService typeService;

    @PostMapping
    public ResultInfo<?> create(@Valid @RequestBody TypeServicePackageDto dto,
                                @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(typeService.create(dto, token))
                .message("Tạo loại dịch vụ thành công")
                .build();
    }

    @PutMapping("/{id}")
    public ResultInfo<?> update(@PathVariable Long id,
                                @Valid @RequestBody TypeServicePackageDto dto,
                                @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(typeService.update(id, dto, token))
                .message("Cập nhật loại dịch vụ thành công")
                .build();
    }

    @GetMapping
    public ResultInfo<?> getAllForCurrentUser(@RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(typeService.getAllByCurrentUser(token))
                .message("OK")
                .build();
    }

    @GetMapping("/{id}")
    public ResultInfo<?> getById(@PathVariable Long id,
                                 @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(typeService.getById(id, token))
                .message("OK")
                .build();
    }

    @DeleteMapping("/{id}")
    public ResultInfo<?> delete(@PathVariable Long id,
                                @RequestHeader("Authorization") String token) {
        typeService.delete(id, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa loại dịch vụ thành công")
                .build();
    }

    @GetMapping("/type-custom/{id}")
    public ResultInfo<?> getAllForCurrent(@PathVariable Long id) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(typeService.getAllByUserId(id))
                .message("OK")
                .build();
    }
}
