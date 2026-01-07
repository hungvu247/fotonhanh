package com.fotonhanh.constant;

public enum TypeCreateSchedule {
    CUSTOM("custom"), // vào profile của photographer và tạo request đặt lịch chụp tự custom
    DEFAULT("default"); // vào service package và chọn lịch chụp theo như photographer đã setup
    private final String message;

    TypeCreateSchedule(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
