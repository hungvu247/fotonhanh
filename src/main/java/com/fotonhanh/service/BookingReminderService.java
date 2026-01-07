package com.fotonhanh.service;

import com.fotonhanh.constant.BookingStatus;
import com.fotonhanh.entity.BookingEntity;
import com.fotonhanh.entity.NotificationEntity;
import com.fotonhanh.entity.UserEntity; // <-- THÊM IMPORT NÀY
import com.fotonhanh.model.notification.CreateNotificationDto;
import com.fotonhanh.repository.BookingRepository;
import com.fotonhanh.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingReminderService {

    private final BookingRepository bookingRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;


    private final EmailService emailService;


    private static final long REMINDER_WINDOW_HOURS = 24;

    @Transactional
    public void sendRemindersForUpcomingBookings() {
        Date now = new Date();
        Date in24Hours = new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(REMINDER_WINDOW_HOURS));

        List<BookingEntity> upcomingBookings = bookingRepository.findByStatusAndStartScheduleDateBetween(
                BookingStatus.CONFIRMED.getValue(),
                now,
                in24Hours
        );

        log.info("Found {} upcoming bookings to remind.", upcomingBookings.size());
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm 'ngày' dd/MM/yyyy");

        for (BookingEntity booking : upcomingBookings) {
            try {

                boolean reminderExists = notificationRepository.existsByTypeAndReferenceId(
                        NotificationEntity.NotificationType.BOOKING,
                        booking.getBookingId()
                );


                UserEntity customer = booking.getCustomer();


                if (!reminderExists && customer != null) {


                    String photographerName = (booking.getBusinessProfile() != null)
                            ? booking.getBusinessProfile().getName()
                            : "studio";
                    String formattedTime = sdf.format(booking.getStartScheduleDate());


                    String notificationMessage = String.format(
                            "Bạn có lịch hẹn chụp ảnh với %s vào lúc %s. Vui lòng chuẩn bị!",
                            photographerName,
                            formattedTime
                    );

                    CreateNotificationDto notificationDto = CreateNotificationDto.builder()
                            .userId(customer.getId()) // ID người nhận
                            .title("Nhắc nhở lịch hẹn")
                            .message(notificationMessage)
                            .type(NotificationEntity.NotificationType.BOOKING)
                            .referenceId(booking.getBookingId())
                            .targetUrl("/booking/view")
                            .build();
                    notificationService.createNotification(notificationDto);



                    if (customer.getEmail() != null && !customer.getEmail().isEmpty()) {
                        String emailSubject = String.format(
                                "Nhắc nhở lịch hẹn chụp ảnh: %s - %s", photographerName, formattedTime);

                        String emailBody = String.format(
                                "Chào %s,\n\n" +
                                        "Đây là email tự động để nhắc nhở về lịch hẹn chụp ảnh của bạn:\n\n" +
                                        "   - Studio/Thợ ảnh: %s\n" +
                                        "   - Thời gian: %s\n\n" +
                                        "Vui lòng đến đúng giờ. Nếu có bất kỳ thay đổi nào, vui lòng liên hệ với chúng tôi.\n" +
                                        "Cảm ơn bạn đã sử dụng dịch vụ!\n\n" +
                                        "Trân trọng,\n" +
                                        "Đội ngũ Fotonhanh.",
                                customer.getFullName(), // (Giả sử UserEntity có getFullName())
                                photographerName,
                                formattedTime
                        );


                        emailService.sendEmail(customer.getEmail(), emailSubject, emailBody);
                    }




                    log.info("Sent reminder (Notification + Email) for bookingId: {}", booking.getBookingId());
                }
            } catch (Exception e) {
                log.error("Failed to send reminder for bookingId: {}. Error: {}",
                        booking.getBookingId(), e.getMessage());
            }
        }
    }
}