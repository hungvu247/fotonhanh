package com.fotonhanh.model.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UpdateScheduleForBookingDto {
    private Long bookingId;
    private Long servicePackageId;
    private Date startTime;
    private Date endTime;
}
