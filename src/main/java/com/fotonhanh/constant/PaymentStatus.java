package com.fotonhanh.constant;

public enum PaymentStatus {
    PENDING(0, "Đang xử lí"),
    CANCELLED(2, "Đã hủy"),
    COMPLETED(3, "Hoàn tất"),
    DEPOSIT_COMPLETE(4, "Hoàn tất tiền cọc"),
    FAILED(5, "Lỗi tiền cọc"),
    REFUND(6, "Trả lại"),
    FAILED_REMAINING(7, "Lỗi thanh toán toàn bộ");
    private final int value;
    private final String description;

    PaymentStatus(int value, String description) {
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
    public static PaymentStatus fromValue(int value) {
        for (PaymentStatus status : PaymentStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown payment value: " + value);
    }


    public static String getDescriptionByValue(int value) {
        return fromValue(value).getDescription();
    }
}
