package com.fotonhanh.constant;

public enum BookingStatus {
    PENDING(0, "Đang chờ xử lý"),
    CONFIRMED(1, "Đã xác nhận"),
    CANCELLED(2, "Đã hủy"),
    COMPLETED(3, "Hoàn tất"),
    REJECT(4, "Từ chối"),
    SHOOT_DONE(5, "Đã chụp ảnh"),
    WAIT_PAY_FULL(6, "Nhận ảnh");


    private final int value;
    private final String description;

    BookingStatus(int value, String description) {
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
        throw new IllegalArgumentException("Unknown BookingStatus value: " + value);
    }

    // Lấy mô tả từ giá trị int (trả ra chữ)
    public static String getDescriptionByValue(int value) {
        return fromValue(value).getDescription();
    }
}
