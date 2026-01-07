package com.fotonhanh.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VoucherStatus {

    INACTIVE(0, "Ngừng hoạt động"),
    ACTIVE(1, "Đang hoạt động"),
    EXPIRED(2, "Đã hết hạn"),
    DELETED(-1, "Đã xóa");

    private final int value;
    private final String label;

    public static VoucherStatus fromValue(Integer value) {
        for (VoucherStatus status : VoucherStatus.values()) {
            if (value != null && status.value == value) {
                return status;
            }
        }
        return INACTIVE;
    }
}