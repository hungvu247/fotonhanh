package com.fotonhanh.model;

import com.fotonhanh.entity.UserEntity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BusinessProfileDTO implements Serializable {

    private Long userId;
    private String name;            // tên photographer / tên studio
    private String licenseNumber;   // giấy phép kinh doanh (nếu là studio)
    private String portfolioIntro;  // giới thiệu portfolio
    private String street;
    private String district;
    private String province;
    private String address;         // địa chỉ cụ thể
    private String linkSocial;
    private String imageId;


}
