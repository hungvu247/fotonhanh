
package com.fotonhanh.model.notification;

import com.fotonhanh.entity.NotificationEntity.NotificationType;
import lombok.*;
import java.util.Date;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationDto {
    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private Long referenceId;
    private String targetUrl;
    private Boolean isRead;

    private Long userId;
    private Date createdAt;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;
}
