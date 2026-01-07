package com.fotonhanh.constant;

public enum ApplicationStatus {
    PENDING(0,"PENDING"),  // Đang chờ duyệt
    APPROVED(1,"APPROVED"), // Đã được duyệt
    REJECTED(2,"REJECTED");  // Bị từ chối
private final int value;
    private final String  description;

ApplicationStatus(int value, String description) {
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
    public static ApplicationStatus fromValue(int value) {
        for (ApplicationStatus status : ApplicationStatus.values()) {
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
