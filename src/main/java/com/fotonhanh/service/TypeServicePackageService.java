package com.fotonhanh.service;

import com.fotonhanh.model.typeServicePackage.TypeServicePackageDto;

import java.util.List;

public interface TypeServicePackageService {

    TypeServicePackageDto create(TypeServicePackageDto dto, String token);

    TypeServicePackageDto update(Long typeId, TypeServicePackageDto dto, String token);

    TypeServicePackageDto getById(Long typeId, String token);

    List<TypeServicePackageDto> getAllByCurrentUser(String token);

    void delete(Long typeId, String token);

    List<TypeServicePackageDto> getAllByUserId(Long userId);
}
