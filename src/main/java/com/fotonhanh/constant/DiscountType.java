package com.fotonhanh.constant;

import com.fotonhanh.model.common.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DiscountType {

    PERCENTAGE(1, "Phần trăm"),
    FIXED_AMOUNT(2, "Tiền mặt");

    private final int value;
    private final String label;

    public static DiscountType fromValue(Integer value) {
        for (DiscountType type : DiscountType.values()) {
            if (value != null && type.value == value) {
                return type;
            }
        }
        throw new BusinessException("Loại giảm giá không hợp lệ: " + value);
    }
}