package com.fotonhanh.constant;

public enum FavoritePhotographerEnum {
    NOT_FOUND("Không tìm thấy trong danh sách yêu thích"),
    DUPLICATE("Đã tồn tại trong danh sách yêu thích"),
    ADD_SUCCESSFULLY("Thêm yêu thích thành công"),
    DELETE_SUCCESSFULLY("Xóa yêu thích thành công");

    private final String message;

    FavoritePhotographerEnum(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
