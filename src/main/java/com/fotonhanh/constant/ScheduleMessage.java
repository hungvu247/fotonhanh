package com.fotonhanh.constant;

public enum ScheduleMessage {

    DELETED_SUCCESS("Xóa khung giờ thành công!"),
    DELETED_FAILED("Xóa khung thời gian bị lỗi! Vui lòng thử lại."),
    PERMISSION_ACCESS("Bạn không có quyền truy cập lịch này!"),
    NOT_FOUND("Không tìm thấy lịch hợp!"),
    CREATED_SUCCESSFULLY("Tạo lịch thành công!");

    private final String message;

    ScheduleMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
