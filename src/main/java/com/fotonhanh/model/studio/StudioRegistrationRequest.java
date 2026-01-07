package com.fotonhanh.model.studio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudioRegistrationRequest {
    private String studioName;
    private String ownerFullName;
    private String email;
    private String phone;
    private String province;
    private String district;
    private String ward;
    private String address;
    private String website;
    private String facebook;
    private String instagram;
    private String tiktok;
    private String licenseNumber;
    private String licenseFileUrl;

    private List<BranchAddressDTO> branches = new ArrayList<>();
}

