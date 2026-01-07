package com.fotonhanh.controller;

import com.fotonhanh.model.ExtraServiceDTO;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.ExtraServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/extra-services")
@RequiredArgsConstructor
public class ExtraServiceController {

    private final ExtraServiceService extraServiceService;

    @PostMapping
    public ResultInfo<?> createExtraService(@Valid @RequestBody ExtraServiceDTO dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(extraServiceService.createExtraService(dto))
                .message("Tạo dịch vụ đi kèm thành công")
                .build();
    }

    @GetMapping("/{id}")
    public ResultInfo<?> getExtraServiceById(@PathVariable Long id) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(extraServiceService.getExtraServiceById(id))
                .message("OK")
                .build();
    }

    @GetMapping("/my-services")
    public ResultInfo<?> getAllExtraServicesForCurrentUser() {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(extraServiceService.getAllExtraServicesForCurrentUser())
                .message("OK")
                .build();
    }

    @PutMapping("/{id}")
    public ResultInfo<?> updateExtraService(@PathVariable Long id, @Valid @RequestBody ExtraServiceDTO dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(extraServiceService.updateExtraService(id, dto))
                .message("Cập nhật dịch vụ đi kèm thành công")
                .build();
    }

    @DeleteMapping("/{id}")
    public ResultInfo<?> deleteExtraService(@PathVariable Long id) {
        extraServiceService.deleteExtraService(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa dịch vụ đi kèm thành công")
                .build();
    }
}