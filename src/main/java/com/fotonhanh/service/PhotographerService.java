package com.fotonhanh.service;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.mapper.PhotographerMapper;
import com.fotonhanh.model.PhotographerDTO;
import com.fotonhanh.repository.PhotographerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PhotographerService {


    Page<PhotographerDTO> searchPhotographers(PhotographerDTO request, Pageable pageable,String role);
    PhotographerDTO getPhotographerDetail(Long userId,String token);

    Page<PhotographerDTO> getTop10byPhotograherRating();
    Page<PhotographerDTO> getTop10byStudioRating();

}
