package com.fotonhanh.service;

import com.fotonhanh.model.favoritePhotographer.FavoritePhotographerRequestDto;
import com.fotonhanh.model.favoritePhotographer.FavoritePhotographerResponseDto;
import com.fotonhanh.model.favoritePhotographer.SearchFavoritePhotographerDto;
import org.springframework.data.domain.Page;

public interface FavoritePhotographerService {
    Page<FavoritePhotographerResponseDto> getAll(SearchFavoritePhotographerDto payload, int page, int size, String token);
    String create(FavoritePhotographerRequestDto payload, String token);
    void delete(FavoritePhotographerRequestDto payload, String token);

    boolean isFavorite(Long businessProfileId, String token);
}
