package com.fotonhanh.service;

import com.fotonhanh.model.PageRequest;
import com.fotonhanh.model.voucher.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface VoucherService {
    VoucherResponseDTO createVoucher(VoucherRequestDTO request, String token);

    VoucherResponseDTO updateVoucher(Long id, VoucherRequestDTO request);

    void deleteVoucher(Long id);

    VoucherResponseDTO getVoucherById(Long id);

    Page<VoucherResponseDTO> getAllVouchers(VoucherFilterDTO filter, PageRequest pageRequest, String token);

    VoucherResponseDTO getVoucherByCode(String code);

//    BigDecimal calculateDiscount(String code, BigDecimal totalOrderValue);

    CheckVoucherResponseDTO calculateDiscount(CheckVoucherRequestDTO request);

    List<VoucherResponseDTO> getVoucherForUsing(UsingVoucherDTO payload, String token);
}
