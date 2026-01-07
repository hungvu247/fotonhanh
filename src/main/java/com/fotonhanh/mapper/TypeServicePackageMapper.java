package com.fotonhanh.mapper;

import com.fotonhanh.entity.TypeServicePackageEntity;

import com.fotonhanh.model.typeServicePackage.TypeServicePackageDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TypeServicePackageMapper {

    @Mapping(source = "businessProfile.userId", target = "businessProfileId")
    TypeServicePackageDto toDto(TypeServicePackageEntity entity);

    @Mapping(target = "businessProfile", ignore = true)
    @Mapping(target = "servicePackages", ignore = true)
    TypeServicePackageEntity toEntity(TypeServicePackageDto dto);
}