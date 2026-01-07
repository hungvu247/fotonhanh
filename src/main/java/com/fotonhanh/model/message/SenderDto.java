package com.fotonhanh.model.message;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SenderDto {
    private Long id;
    private String fullName;
    private String username;
    private String avatarUrl;
}