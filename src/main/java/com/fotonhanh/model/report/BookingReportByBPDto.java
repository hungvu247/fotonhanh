package com.fotonhanh.model.report;

import lombok.*;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingReportByBPDto {
    private Long businessProfileId;
    private String businessProfileName;

    private Long totalBookings;
    private Long pending;
    private Long confirmed;
    private Long canceled;
    private Long completed;
    private Long rejected;
    private Long shootDone;
    private Long waitPayFull;

    private Date firstSchedule;
    private Date lastSchedule;
    private Long totalRevenue;
    private Long completedRevenue;
}
