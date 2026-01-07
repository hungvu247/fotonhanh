package com.fotonhanh.model.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AddToCartDTO {
    private Long id;
    private Long servicePackageId;
    private List<Long> extraServicePackageId;
    private Date startScheduleDate;
    private Date endScheduleDate;
}
