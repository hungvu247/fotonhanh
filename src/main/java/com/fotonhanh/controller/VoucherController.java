package com.fotonhanh.controller;

import com.fotonhanh.model.Request;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.voucher.*;
import com.fotonhanh.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/voucher")
public class VoucherController {
    private final VoucherService voucherService;

    @PostMapping("/get-for-using")
    public ResultInfo<?> getVoucherByProviderName(@RequestBody UsingVoucherDTO payload,
                                                  @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .data(voucherService.getVoucherForUsing(payload, token))
                .message("Lấy danh sách voucher thành công")
                .status(ResultInfo.RESULT_OK)
                .build();
    }

    @PostMapping("/get-all")
    public ResultInfo<?> getAllVouchers(@RequestBody Request<VoucherFilterDTO> payload,
                                        @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .data(voucherService.getAllVouchers(payload.getDataRequest(), payload.getPageRequest(), token))
                .build();
    }

    @PostMapping("/create")
    public ResultInfo<?> createVoucher(@RequestBody @Valid VoucherRequestDTO request,
                                       @RequestHeader("Authorization") String token) {
        VoucherResponseDTO response = voucherService.createVoucher(request, token);
        return ResultInfo.builder()
                .data(response)
                .message("Tạo voucher thành công")
                .status(ResultInfo.RESULT_OK)
                .build();
    }

    @PutMapping("update/{id}")
    public ResultInfo<?> updateVoucher(
            @PathVariable Long id,
            @RequestBody @Valid VoucherRequestDTO request) {
        return ResultInfo.builder()
                .data(voucherService.updateVoucher(id, request))
                .message("Cập nhật voucher thành công")
                .status(ResultInfo.RESULT_OK)
                .build();
    }


    @DeleteMapping("delete/{id}")
    public ResultInfo<?> deleteVoucher(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Xóa voucher thành công")
                .build();
    }

    @PostMapping("/check-voucher")
    public ResultInfo<?> checkVoucher(@RequestBody CheckVoucherRequestDTO request) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(voucherService.calculateDiscount(request))
                .build();
    }
}
