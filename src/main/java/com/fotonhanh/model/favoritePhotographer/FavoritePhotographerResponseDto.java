package com.fotonhanh.model.favoritePhotographer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FavoritePhotographerResponseDto {
    private Long id;
    private Long businessProfileId;
    private String businessName;
    private String role;
    private Date createdAt;
    private String createdBy;
}
