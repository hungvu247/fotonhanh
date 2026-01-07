package com.fotonhanh.controller;

import com.fotonhanh.model.Request;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.favoritePhotographer.FavoritePhotographerRequestDto;
import com.fotonhanh.model.favoritePhotographer.SearchFavoritePhotographerDto;
import com.fotonhanh.service.FavoritePhotographerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/favorite-photographer")
public class FavoritePhotographerController {
    private final FavoritePhotographerService favoritePhotographerService;

    @PostMapping("/get-all")
    public ResultInfo<?> getAll(@RequestBody Request<SearchFavoritePhotographerDto> payload,
                                @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(favoritePhotographerService.getAll(payload.getDataRequest(),
                        payload.getPageRequest().getPage(),
                        payload.getPageRequest().getSize(),
                        token))
                .build();
    }

    @PostMapping("/create")
    public ResultInfo<?> createFavoritePhotographer(@RequestBody FavoritePhotographerRequestDto payload,
                                                    @RequestHeader("Authorization") String token) {
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message(favoritePhotographerService.create(payload, token))
                .build();
    }

    @PutMapping("/delete")
    public ResultInfo<?> deleteFavoritePhotographer(@RequestBody FavoritePhotographerRequestDto payload,
                                                    @RequestHeader("Authorization") String token) {
        favoritePhotographerService.delete(payload, token);
        return ResultInfo.builder()
                .message("Ok")
                .status(ResultInfo.RESULT_OK)
                .build();
    }

    @GetMapping("/check/{businessProfileId}")
    public ResultInfo<?> checkFavorite(@PathVariable Long businessProfileId,
                                       @RequestHeader(value = "Authorization", required = false) String token) {
        boolean isFavorite = favoritePhotographerService.isFavorite(businessProfileId, token);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(isFavorite)
                .build();
    }


}
