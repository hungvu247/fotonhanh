package com.fotonhanh.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CustomScheduleRequest {
    private Long photographerId;
    private Integer duration;
    private Date startDateTime;
    private LocalTime startTime;
    private LocalTime endTime;
    private Long servicePackageId;
    private String customerUsername;
}
