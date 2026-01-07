package com.fotonhanh.model.servicePackage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServicePackageImageDto {
    private Integer imageId;
    private String imageUrl;
    private String caption;
    private Boolean isPrimary;
}