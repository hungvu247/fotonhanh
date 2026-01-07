package com.fotonhanh.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchStudioDto {
    private Long studioId;
    private String studioName;
    private String provinceName;
    private String districtName;
    private String streetName;
    private String licenseNumber;
    private String manager;
    private Boolean isVerified;
    private Boolean status;
    private Integer rating;
    private Integer page;
    private Integer size;
}
