package com.fotonhanh.service;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.PhotographerDTO;
import com.fotonhanh.model.booking.SelectUserDto;

import java.util.List;
import java.util.Set;

public interface UserService {
    UserEntity getUserByUserName(String userName);

    UserEntity getUserById(Long id);

    Set<String> getRoleNames(String username);
    PhotographerDTO getProfile (String username);
    void updateMyProfile(String username, PhotographerDTO updateDTO);
    List<SelectUserDto> getProvideServiceForSelect();

    Double getBalance(String token);
}
