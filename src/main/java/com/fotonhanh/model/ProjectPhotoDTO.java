package com.fotonhanh.model;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectPhotoDTO {

    private Long id;
    private Long projectId;
    private String imageUrl;
    private String caption;
    private Integer sortOrder;
    private LocalDateTime uploadedAt;
}