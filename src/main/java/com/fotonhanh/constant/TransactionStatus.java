package com.fotonhanh.constant;

public enum TransactionStatus {
    PENDING(0, "Đang xử lí"),
    CANCELLED(1, "Đã hủy"),
    COMPLETED(2, "Hoàn tất");

    private final int value;
    private final String description;

    TransactionStatus(int value, String description) {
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
    public static BookingStatus fromValue(int value) {
        for (BookingStatus status : BookingStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown payment value: " + value);
    }

    // Lấy mô tả từ giá trị int (trả ra chữ)
    public static String getDescriptionByValue(int value) {
        return fromValue(value).getDescription();
    }
}
