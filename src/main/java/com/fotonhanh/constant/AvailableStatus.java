package com.fotonhanh.constant;

public enum AvailableStatus {

    REST(1, "Nghỉ"),
    BOOKED(3, "Đã được đặt"),
    WORK(2, "Làm");

    private final int value;
    private final String description;

    AvailableStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
