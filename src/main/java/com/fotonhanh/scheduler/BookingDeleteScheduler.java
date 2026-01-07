package com.fotonhanh.scheduler;

import com.fotonhanh.entity.BookingEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.repository.BookingRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingDeleteScheduler {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    @Value("${booking.page}")
    private String BOOKING_PAGE_URL;

    @Scheduled(cron = "0 22 16 * * ?", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public void scanAndCancelExpiredBookings() {
        log.info("Bắt đầu quét các booking PENDING đã hết hạn...");

        Date now = new Date();
        List<BookingEntity> expiredBookings = bookingRepository.findAllByStatusAndStartScheduleDateBefore(
                com.fotonhanh.constant.BookingStatus.PENDING.getValue(),
                now
        );

        if (expiredBookings.isEmpty()) {
            log.info("Không tìm thấy booking nào hết hạn.");
            return;
        }

        log.info("Tìm thấy {} booking hết hạn. Tiến hành hủy...", expiredBookings.size());
        List<UserEntity> userEntities = new ArrayList<>();
        for (BookingEntity booking : expiredBookings) {
            booking.setStatus(com.fotonhanh.constant.BookingStatus.CANCELLED.getValue());

            booking.setUpdatedAt(now);

            booking.setUpdatedBy("SYSTEM_SCHEDULER");

            UserEntity customer = booking.getCustomer();
            customer.setAccountBalance(customer.getAccountBalance() + booking.getDeposit());
            userEntities.add(customer);
            try {
                emailService.sendEmailBookingExpired(booking.getBookingId(), BOOKING_PAGE_URL);
            } catch (Exception e) {
                log.error("Lỗi gửi mail scheduler: {}", e.getMessage());
            }
        }

        bookingRepository.saveAll(expiredBookings);
        userRepository.saveAll(userEntities);

        log.info("Đã hủy thành công {} booking.", expiredBookings.size());
    }
}