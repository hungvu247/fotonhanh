package com.fotonhanh.model.favoritePhotographer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoritePhotographerRequestDto {
    private Long id;
    private Long businessProfileId;
}