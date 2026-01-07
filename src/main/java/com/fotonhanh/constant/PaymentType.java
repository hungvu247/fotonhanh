package com.fotonhanh.constant;

import lombok.Getter;


@Getter
public enum PaymentType {
    DIRECT_PAYMENT(0, "Thanh toán trực tiếp"),
    ONLINE_PAYMENT(1, "Thanh toán online"), ADD_TO_ACCOUNT_BALANCE(2, "Thanh toán bằng số dư tài khoản");
    private final int value;
    private final String description;

    PaymentType(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /** Lấy enum từ giá trị int */
    public static PaymentType fromValue(int value) {
        for (PaymentType type : PaymentType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown PaymentType value: " + value);
    }

    /** Lấy mô tả từ giá trị int */
    public static String getDescriptionByValue(int value) {
        return fromValue(value).getDescription();
    }
}
