package com.fotonhanh.model.booking;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class SelectServiceDto {
    private Long packageId;
    private String name;
}
