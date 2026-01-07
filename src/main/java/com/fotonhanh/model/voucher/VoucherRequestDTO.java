package com.fotonhanh.model.voucher;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class VoucherRequestDTO {

    private String code;

    private String description;

    @NotNull(message = "Loại giảm giá không được để trống (1: %, 2: Tiền mặt)")
    @Min(value = 1, message = "Loại không hợp lệ")
    @Max(value = 2, message = "Loại không hợp lệ")
    private Integer discountType;

    @NotNull(message = "Giá trị giảm không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá trị giảm phải lớn hơn 0")
    private BigDecimal discountValue;

    private BigDecimal maxDiscountAmount;

    @DecimalMin(value = "0.0", message = "Giá trị đơn tối thiểu không được âm")
    private BigDecimal minOrderValue;


    @NotNull(message = "Ngày kết thúc không được để trống")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    @Min(value = 1, message = "Số lượng phát hành tối thiểu là 1")
    private Integer usageLimit;

    @NotNull(message = "Trạng thái không được để trống")
    private Integer status;
}
