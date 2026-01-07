package com.fotonhanh.constant;

public enum BusinessLocationMessageEnum {
    CREATE_SUCCESSFULLY("Thêm địa chỉ thành công");

    private final String message;
    BusinessLocationMessageEnum(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
