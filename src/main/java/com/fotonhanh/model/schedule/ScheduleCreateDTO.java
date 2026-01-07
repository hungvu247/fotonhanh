package com.fotonhanh.model.schedule;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleCreateDTO {

    @NotNull(message = "Thời gian bắt đầu không được để trống")
    //@FutureOrPresent(message = "Thời gian bắt đầu phải là hiện tại hoặc tương lai")
    private Date startDateTime;

    @NotNull(message = "Thời gian kết thúc không được để trống")
    //@FutureOrPresent(message = "Thời gian kết thúc phải là hiện tại hoặc tương lai")
    private Date endDateTime;

//    @Positive(message = "ID gói dịch vụ phải là số dương")
//    private Long servicePackageId;
    private int availableStatus;

}
