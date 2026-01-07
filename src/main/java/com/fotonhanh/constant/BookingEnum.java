package com.fotonhanh.constant;

public enum BookingEnum {
    BOOKING_SUCCESSFULLY("Booking thành công"),
    BOOKING_DESCRIPTION("Thanh toan tien coc"),
    BOOKING_DESCRIPTION_REMAINING("Thanh toan hoan thien"),
    NOT_FOUND("Không tìm thấy booking"),
    START_AFTER_END("Ngày bắt đầu không được ứng sau ngày kết thúc"),
    DATE_IN_THE_PAST("Ngày được chọn không được nằm trong quá khứ"),
    LOWER_MIN_PRICE("Không thể chọn phương thức QR code với đơn giá dưới 10.000 VND");
    private final String message;
    BookingEnum(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
