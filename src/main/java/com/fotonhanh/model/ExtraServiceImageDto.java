package com.fotonhanh.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExtraServiceImageDto {
    private Integer imageId;
    private String imageUrl;
    private String caption;
    private Boolean isPrimary;
}