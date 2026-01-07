package com.fotonhanh.model.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ScheduleWithUserNameRequest {
    private String username;
    private List<DaySchedule> schedules;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class DaySchedule {
        private int dayOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private Integer duration;
        private Date startDateTime;
        private Date endDateTime;
    }
}
