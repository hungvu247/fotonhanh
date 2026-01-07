
package com.fotonhanh.model.report;

import lombok.*;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingReportByDayDto {
    private LocalDate day;
    private Long totalBookings;
    private Long pending;
    private Long confirmed;
    private Long canceled;
    private Long completed;
    private Long rejected;
    private Long shootDone;
    private Long waitPayFull;
    private Long totalRevenue;
    private Long completedRevenue;
}
