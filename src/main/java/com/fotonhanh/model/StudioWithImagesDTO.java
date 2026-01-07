package com.fotonhanh.model;

import com.fotonhanh.entity.BusinessProfileImageEntity;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudioWithImagesDTO {
    private long studioId;
    private String studioName;
    private String licenseNumber;
    private String province;
    private String district;
    private String street;
    private long managerId;
    private Boolean status;

    private List<BusinessProfileImageEntity> images;
}
