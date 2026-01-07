package com.fotonhanh.mapper;

import com.fotonhanh.entity.ExtraServiceEntity;
import com.fotonhanh.entity.ServicePackageEntity;
import com.fotonhanh.model.ExtraServiceDTO;
import com.fotonhanh.model.servicePackage.ServicePackageDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ServicePackageMapper {

    @Mapping(source = "packageId", target = "id")
    @Mapping(source = "typeServicePackage.typeId", target = "typeId")
    @Mapping(source = "turnaroundTime", target = "turnaroundTime")
    @Mapping(source = "includedExtraServices", target = "includedExtraServices")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "approvalStatus", target = "approvalStatus")
    @Mapping(source = "approvedAt", target = "approvedAt")
    @Mapping(source = "approvedBy", target = "approvedBy")
    @Mapping(source = "rejectionReason", target = "rejectionReason")
    @Mapping(source = "typeServicePackage.businessProfile.name",
            target = "businessProfileName")
    @Mapping(source = "category.name",
            target = "categoryName")
    ServicePackageDto toDto(ServicePackageEntity entity);

    @Mapping(source = "id", target = "packageId")
    @Mapping(target = "turnaroundTime",
            expression = "java(dto.getTurnaroundTime()!=null ? com.fotonhanh.entity.ServicePackageEntity.TurnaroundTime.valueOf(dto.getTurnaroundTime()) : null)")
    @Mapping(target = "typeServicePackage", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "includedExtraServices", ignore = true)
    ServicePackageEntity toEntity(ServicePackageDto dto);
    ExtraServiceDTO extraServiceToDto(ExtraServiceEntity entity);
}