package com.fotonhanh.constant;

public enum AvailableStaff {
    DISABLED(1, "Nghỉ"),
    ENABLED(2, "Làm");

    private final int value;
    private final String description;

    AvailableStaff(int value, String description) {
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
