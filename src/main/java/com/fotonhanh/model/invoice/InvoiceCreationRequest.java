package com.fotonhanh.model.invoice;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class InvoiceCreationRequest {

    @NotBlank(message = "Mã hóa đơn không được để trống")
    @Size(max = 50, message = "Mã hóa đơn không được vượt quá 50 ký tự")
    private String invoiceCode;

    @NotNull(message = "Ngày lập hóa đơn là bắt buộc")
    @PastOrPresent(message = "Ngày lập không được là tương lai")
    private Date releaseDate;

    @NotNull(message = "Ngày đáo hạn là bắt buộc")
    @Future(message = "Ngày đáo hạn phải là ngày trong tương lai")
    private Date dueDate;

//    @NotNull(message = "ID khách hàng là bắt buộc")
//    @Positive(message = "ID khách hàng phải là số dương")
//    private Long customerId;
//
//    @NotNull(message = "ID gói dịch vụ là bắt buộc")
//    @Positive(message = "ID gói dịch vụ phải là số dương")
//    private Long packageServiceId;

    @NotNull(message = "Tổng tiền là bắt buộc")
    @Positive(message = "Tổng tiền phải lớn hơn 0")
    @Min(value = 1000, message = "Tổng tiền tối thiểu là 1.000 VNĐ")
    private Double totalPrice;

    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự")
    private String description;

//    @PositiveOrZero(message = "Thuế phải >= 0")
//    private Double tax;

    @NotNull(message = "ID đặt lịch là bắt buộc")
    private Long bookingId;
}
