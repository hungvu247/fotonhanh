package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.NotificationEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.notification.CreateNotificationDto;
import com.fotonhanh.model.notification.NotificationDto;
import com.fotonhanh.repository.NotificationRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder; // <-- THÊM
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional; // <-- THÊM
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public NotificationDto createNotification(CreateNotificationDto dto) {
        UserEntity user = null;

        if (dto.getUserId() != null) {
            user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found: " + dto.getUserId()));
        } else {

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                String principal = auth.getName();
                Optional<UserEntity> opt = userRepository.findByUsername(principal);
                if (opt.isEmpty()) {
                    opt = userRepository.findByEmail(principal);
                }
                user = opt.orElse(null);
            }
        }

        NotificationEntity entity = NotificationEntity.builder()
                .title(dto.getTitle())
                .message(dto.getMessage())
                .type(dto.getType())
                .referenceId(dto.getReferenceId())
                .targetUrl(dto.getTargetUrl())
                .user(user)
                .isRead(false)
                .build();

        NotificationEntity saved = notificationRepository.save(entity);
        return toDto(saved);
    }

    @Override
    public List<NotificationDto> getNotificationsByUser(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        return notificationRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
    }

    private NotificationDto toDto(NotificationEntity e) {
        return NotificationDto.builder()
                .id(e.getNotificationId())
                .title(e.getTitle())
                .message(e.getMessage())
                .type(e.getType())
                .referenceId(e.getReferenceId())
                .targetUrl(e.getTargetUrl())
                .isRead(e.getIsRead())
                .userId(e.getUser() != null ? e.getUser().getId() : null)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .createdBy(e.getCreatedBy())
                .updatedBy(e.getUpdatedBy())
                .build();
    }
}
