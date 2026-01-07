package com.fotonhanh.model.schedule;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateScheduleRequestDTO {
    @NotNull(message = "ID lịch trình không được để trống")
    @Positive(message = "ID lịch trình phải là số dương hợp lệ")
    private Long scheduleId;

    // 2. startDateTime: Bắt buộc và phải là thời điểm hiện tại hoặc tương lai
    @NotNull(message = "Thời gian bắt đầu không được để trống")
    @FutureOrPresent(message = "Thời gian bắt đầu phải là hiện tại hoặc tương lai")
    private Date startDateTime;

    // 3. endDateTime: Bắt buộc và phải là thời điểm hiện tại hoặc tương lai
    @NotNull(message = "Thời gian kết thúc không được để trống")
    @FutureOrPresent(message = "Thời gian kết thúc phải là hiện tại hoặc tương lai")
    private Date endDateTime;

    @Min(value = 1, message = "Trạng thái phải lớn hơn hoặc bằng 1.")
    @Max(value = 3, message = "Trạng thái phải nhỏ hơn hoặc bằng 3.")
    private int availableStatus;
}
