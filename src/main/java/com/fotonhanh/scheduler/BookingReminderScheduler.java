package com.fotonhanh.scheduler;

import com.fotonhanh.service.BookingReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingReminderScheduler {

    private final BookingReminderService bookingReminderService;
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


    @Scheduled(cron = "0 0 * * * ?")
    public void checkAndSendBookingReminders() {
        log.info("Running BookingReminderScheduler at {}", sdf.format(new Date()));
        try {
            bookingReminderService.sendRemindersForUpcomingBookings();
            log.info("BookingReminderScheduler finished successfully.");
        } catch (Exception e) {
            log.error("Error running BookingReminderScheduler: {}", e.getMessage(), e);
        }
    }
}