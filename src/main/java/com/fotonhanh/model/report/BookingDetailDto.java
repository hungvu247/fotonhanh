package com.fotonhanh.model.report;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDetailDto {
    private Long bookingId;
    private String customerName;
    private String servicePackageName;
    private String servicePackageTypeName;
    private Date bookingCreatedAt;
    private Date scheduleStartDate;
    private Integer status;
    private Long totalPrice;

}

