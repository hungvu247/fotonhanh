package com.fotonhanh.model.admin;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserDto {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private Boolean enabled;
    private Set<String> roles;
    private String businessName;
}

