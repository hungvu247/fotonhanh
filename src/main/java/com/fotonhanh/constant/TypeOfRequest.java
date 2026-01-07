package com.fotonhanh.constant;

public enum TypeOfRequest {
    CREATE_NEW(0, "Tạo mới"),
    CANCEL(1, "Hủy"),
    CANCEL_BY_PROVIDER(2, "Hủy bởi người chụp");

    private final int value;
    private final String description;

    TypeOfRequest(int value, String description) {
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
