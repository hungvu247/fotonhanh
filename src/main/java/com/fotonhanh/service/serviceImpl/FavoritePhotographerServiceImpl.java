package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.FavoritePhotographerEnum;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.FavoritePhotographerEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.favoritePhotographer.FavoritePhotographerRequestDto;
import com.fotonhanh.model.favoritePhotographer.FavoritePhotographerResponseDto;
import com.fotonhanh.model.favoritePhotographer.SearchFavoritePhotographerDto;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.FavoritePhotographerRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.FavoritePhotographerService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class FavoritePhotographerServiceImpl implements FavoritePhotographerService {
    private final FavoritePhotographerRepository favoritePhotographerRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    @Override
    public Page<FavoritePhotographerResponseDto> getAll(SearchFavoritePhotographerDto payload, int page, int size, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        Pageable pageable = PageRequest.of(page, size);
        return favoritePhotographerRepository.searchFavoritePhotographers(payload.getKeyword(), username, pageable);
    }

    @Override
    public String create(FavoritePhotographerRequestDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity customer = userRepository.getFirstByUsername(username);

        BusinessProfileEntity provideService = businessProfileRepository.getFirstByUserId(payload.getBusinessProfileId());

        FavoritePhotographerEntity existed = favoritePhotographerRepository
                .getFirstByCustomerAndBusinessProfile(customer, provideService);
        if(existed != null) {
            favoritePhotographerRepository.delete(existed);
            return FavoritePhotographerEnum.DELETE_SUCCESSFULLY.getMessage();
        }else {
            FavoritePhotographerEntity data = FavoritePhotographerEntity.builder()
                    .customer(customer)
                    .businessProfile(provideService)
                    .build();
            favoritePhotographerRepository.save(data);
            return FavoritePhotographerEnum.ADD_SUCCESSFULLY.getMessage();
        }

    }

    @Override
    public void delete(FavoritePhotographerRequestDto payload, String token) {
        FavoritePhotographerEntity delete = favoritePhotographerRepository.getFirstById(payload.getId());
        if(delete == null) {
            throw new BusinessException(FavoritePhotographerEnum.NOT_FOUND.getMessage());
        }
        favoritePhotographerRepository.delete(delete);
    }

    @Override
    public boolean isFavorite(Long businessProfileId, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity customer = userRepository.getFirstByUsername(username);
        BusinessProfileEntity photographer = businessProfileRepository.getFirstByUserId(businessProfileId);

        return favoritePhotographerRepository
                .getFirstByCustomerAndBusinessProfile(customer, photographer) != null;
    }
}
