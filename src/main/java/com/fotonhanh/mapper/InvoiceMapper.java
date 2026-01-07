package com.fotonhanh.mapper;

import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.InvoiceEntity;
import com.fotonhanh.entity.ServicePackageEntity;
import com.fotonhanh.model.invoice.InvoiceCreationRequest;
import com.fotonhanh.model.invoice.InvoiceCreationResponse;
import com.fotonhanh.model.invoice.InvoiceResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    InvoiceMapper INSTANCE = Mappers.getMapper(InvoiceMapper.class);

    // Request → Entity
    @Mapping(target = "invoiceId", ignore = true)
    @Mapping(target = "invoiceCode", source = "invoiceCode")
    @Mapping(target = "releaseDate", source = "releaseDate")
    @Mapping(target = "dueDate", source = "dueDate")
    @Mapping(target = "totalPrice", source = "totalPrice")
//    @Mapping(target = "tax", source = "tax")
    @Mapping(target = "description", source = "description")
//    @Mapping(target = "servicePackage", source = "packageServiceId", qualifiedByName = "servicePackageFromId")
//    @Mapping(target = "customerProfile", source = "customerId", qualifiedByName = "businessProfileFromId")
    @Mapping(target = "booking", ignore = true) // Sẽ set sau
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    InvoiceEntity toEntity(InvoiceCreationRequest request);

    // Entity → Response
    @Mapping(target = "customerName", source = "customerProfile.name")
    @Mapping(target = "packageServiceName", source = "servicePackage.name")
    InvoiceCreationResponse toResponse(InvoiceEntity entity);

    @Mapping(target = "customerName", source = "booking.customer.fullName")
    @Mapping(target = "customerEmail", source = "booking.customer.email")
    @Mapping(target = "customerPhoneNumber", source = "booking.customer.phone")
    @Mapping(target = "customerAddress", source = "customerProfile.address")

    @Mapping(target = "serviceName", source = "servicePackage.name")
    @Mapping(target = "providerName", source = "booking.businessProfile.name")
    @Mapping(target = "providerEmail", source = "booking.businessProfile.user.email")

    @Mapping(target = "servicePrice", source = "servicePackage.price")
    @Mapping(target = "startDate", source = "booking.startScheduleDate")
    @Mapping(target = "endDate", source = "booking.endScheduleDate")

//    @Mapping(target = "tax", source = "tax")
    @Mapping(target = "totalPrice", source = "totalPrice")
    InvoiceResponse toInvoiceResponse(InvoiceEntity entity);

    // === Mapper phụ cho quan hệ ===
    @Named("servicePackageFromId")
    default ServicePackageEntity servicePackageFromId(Long id) {
        if (id == null) return null;
        ServicePackageEntity sp = new ServicePackageEntity();
        sp.setPackageId(id);
        return sp;
    }

    @Named("businessProfileFromId")
    default BusinessProfileEntity businessProfileFromId(Long id) {
        if (id == null) return null;
        BusinessProfileEntity bp = new BusinessProfileEntity();
        bp.setUserId(id);
        return bp;
    }
}

