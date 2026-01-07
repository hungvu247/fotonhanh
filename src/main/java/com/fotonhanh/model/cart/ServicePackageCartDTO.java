package com.fotonhanh.model.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ServicePackageCartDTO {
    private Long id;
    private String name;
    private String image;
    private Double price;
    private Double deposit;
    private Long servicePackageId;
    private Date startScheduleDate;
    private Date endScheduleDate;
    private String providerName;
    private Long providerId;
    private String usernameProvider;
    private Set<ExtraServicePackageCartDTO> extraServices;
}
