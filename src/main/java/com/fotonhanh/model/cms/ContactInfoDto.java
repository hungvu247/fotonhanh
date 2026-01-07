package com.fotonhanh.model.cms;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactInfoDto {
    private String email;
    private String phone;
    private String address;
    private String facebook;
    private String zalo;
    private String website;
}

