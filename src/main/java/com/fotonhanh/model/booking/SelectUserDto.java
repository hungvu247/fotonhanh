package com.fotonhanh.model.booking;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class SelectUserDto {
    private Long id;
    private String username;
}
