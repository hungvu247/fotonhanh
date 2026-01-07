package com.fotonhanh.controller;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.notification.CreateNotificationDto;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.BookingReminderService;
import com.fotonhanh.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final BookingReminderService bookingReminderService;

    @PostMapping
    public ResultInfo<?> create(@Valid @RequestBody CreateNotificationDto dto) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Notification created")
                .data(notificationService.createNotification(dto))
                .build();
    }

    @GetMapping("/user/{userId}")
    public ResultInfo<?> getByUser(@PathVariable Long userId) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(notificationService.getNotificationsByUser(userId))
                .build();
    }

    @PostMapping("/{id}/read")
    public ResultInfo<?> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Marked as read")
                .build();
    }

    @GetMapping("/me")
    public ResultInfo<?> getMyNotifications(Authentication auth) {
        String principal = auth.getName();
        Long userId = userRepository.findByUsername(principal)
                .or(() -> userRepository.findByEmail(principal))
                .map(UserEntity::getId)
                .orElseThrow(() -> new RuntimeException("User not found: " + principal));

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(notificationService.getNotificationsByUser(userId))
                .build();
    }

    @GetMapping("/test/run-booking-reminder")
    public ResultInfo<?> runReminderManually() {

        bookingReminderService.sendRemindersForUpcomingBookings();


        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Scheduler ran manually!")
                .build();
    }


}
