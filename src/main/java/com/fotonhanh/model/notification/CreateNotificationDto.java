
package com.fotonhanh.model.notification;

import com.fotonhanh.entity.NotificationEntity.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateNotificationDto {

    @NotBlank(message = "title is required")
    private String title;

    private String message;

    @NotNull(message = "type is required")
    private NotificationType type;

    @NotNull(message = "referenceId is required")
    private Long referenceId;

    @NotBlank(message = "targetUrl is required")
    private String targetUrl;


    private Long userId;
}
