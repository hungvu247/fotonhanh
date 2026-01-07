package com.fotonhanh.service;

import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.request.ApprovalRequest;
import com.fotonhanh.model.request.ModifyPackageExtrasRequest;
import com.fotonhanh.model.servicePackage.SearchServicePackageDto;
import com.fotonhanh.model.servicePackage.ServicePackageDto;

import java.util.List;

public interface ServicePackageService {


    ServicePackageDto create(ServicePackageDto payload, String token);


    ServicePackageDto update(Long id, ServicePackageDto payload, String token);


    void deleteById(Long id, String token);


    ServicePackageDto getById(Long id);


    PageResponse<ServicePackageDto> getAll(SearchServicePackageDto payload, int page, int size, boolean activeOnly);


    List<ServicePackageDto> getAllByBusinessProfileId(Long businessProfileId);


    ServicePackageDto addMultipleExtraServicesToPackage(Long packageId, ModifyPackageExtrasRequest request, String token);


    ServicePackageDto removeMultipleExtraServicesFromPackage(Long packageId, ModifyPackageExtrasRequest request, String token);
    PageResponse<ServicePackageDto> getAllForOwner(
            SearchServicePackageDto payload,
            int page,
            int size,
            String token
    );


    ServicePackageDto updateExtraServicesForPackage(Long packageId, ModifyPackageExtrasRequest request, String token);
    ServicePackageDto approvePackage(Long packageId, ApprovalRequest request, String token);

    PageResponse<ServicePackageDto> getPendingPackages(int page, int size, String token);

    Long countPendingPackages(String token);
    PageResponse<ServicePackageDto> getAllForAdmin(
            SearchServicePackageDto payload,
            int page,
            int size,
            String token
    );
}
