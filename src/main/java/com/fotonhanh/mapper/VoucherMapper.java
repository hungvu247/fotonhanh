package com.fotonhanh.mapper;


import com.fotonhanh.entity.VoucherEntity;
import com.fotonhanh.model.voucher.VoucherRequestDTO;
import com.fotonhanh.model.voucher.VoucherResponseDTO;
import com.fotonhanh.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Date;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))

public class VoucherMapper {
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 8;
    private final VoucherRepository voucherRepository;

    public VoucherResponseDTO toResponse(VoucherEntity entity) {
        if (entity == null) return null;

        return VoucherResponseDTO.builder()
                .voucherId(entity.getVoucherId())
                .code(entity.getCode())
                .description(entity.getDescription())
                .discountType(entity.getDiscountType())
                .discountTypeLabel(entity.getDiscountType() == 1 ? "Phần trăm" : "Tiền mặt")
                .discountValue(entity.getDiscountValue())
                .maxDiscountAmount(entity.getMaxDiscountAmount())
                .minOrderValue(entity.getMinOrderValue())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .usageLimit(entity.getUsageLimit())
                .usageCount(entity.getUsageCount())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .createdBy(entity.getCreatedBy())
                .build();
    }

    public VoucherEntity toEntity(VoucherRequestDTO request) {
        if (request == null) return null;

        return VoucherEntity.builder()
                .code((request.getCode() != null && !request.getCode().trim().isEmpty()) ? request.getCode() : generateUniqueCode())
                .description(request.getDescription())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .minOrderValue(request.getMinOrderValue())
                .startDate(new Date())
                .endDate(request.getEndDate())
                .usageLimit(request.getUsageLimit())
                .status(request.getStatus())
                .usageCount(0) // Mặc định khi tạo mới là 0
                .build();
    }

    private String generateUniqueCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        String generatedCode;
        do {
            sb.setLength(0);
            for (int i = 0; i < CODE_LENGTH; i++) {
                int randomIndex = random.nextInt(CHARACTERS.length());
                sb.append(CHARACTERS.charAt(randomIndex));
            }
            generatedCode = sb.toString();
        } while (voucherRepository.existsByCode(generatedCode));
        return generatedCode;
    }

    public void updateEntity(VoucherEntity entity, VoucherRequestDTO request) {
        entity.setCode(request.getCode());
        entity.setDescription(request.getDescription());
        entity.setDiscountType(request.getDiscountType());
        entity.setDiscountValue(request.getDiscountValue());
        entity.setMaxDiscountAmount(request.getMaxDiscountAmount());
        entity.setMinOrderValue(request.getMinOrderValue());
        entity.setStartDate(entity.getStartDate());
        entity.setEndDate(request.getEndDate());
        entity.setUsageLimit(request.getUsageLimit());
        entity.setStatus(request.getStatus());
    }
}