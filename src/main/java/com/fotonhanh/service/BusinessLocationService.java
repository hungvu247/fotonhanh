package com.fotonhanh.service;


import com.fotonhanh.entity.BusinessLocationEntity;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.BusinessLocationDTO;
import com.fotonhanh.model.BusinessLocationResponse;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public interface BusinessLocationService {
    BusinessLocationDTO createLocation(BusinessLocationDTO request, String username);
    BusinessLocationEntity setPrimaryLocation(Long locationId, String username);
    BusinessLocationEntity getLocationById(Long id);
    void deleteLocation(Long id,String userName);
    List<BusinessLocationEntity> getLocationsByUsername(String username) throws NoSuchElementException;
    List<BusinessLocationEntity> getLocationsByUser(UserEntity user);
    BusinessLocationEntity updateLocation(Long id, BusinessLocationDTO locationDTO, String username)
            throws NoSuchElementException, IllegalArgumentException;
    List<BusinessLocationResponse>getLocationByUser(Long id );

}
