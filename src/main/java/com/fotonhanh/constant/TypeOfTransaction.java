package com.fotonhanh.constant;

public enum TypeOfTransaction {
    RECHARGE(0, "Nạp tiền"),
    TRANSFER(1, "Chuyển tiền"),
    WITH_DRAW(2, "Rút tiền"),
    REFUND(3, "Hoàn tiền");

    private final int value;
    private final String description;

    TypeOfTransaction(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    // Lấy enum từ giá trị int
    public static TypeOfRequest fromValue(int value) {
        for (TypeOfRequest status : TypeOfRequest.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown BookingStatus value: " + value);
    }

    // Lấy mô tả từ giá trị int (trả ra chữ)
    public static String getDescriptionByValue(int value) {
        return fromValue(value).getDescription();
    }
}
