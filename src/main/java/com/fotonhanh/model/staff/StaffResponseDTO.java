package com.fotonhanh.model.staff;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffResponseDTO {

    private String staffName;
    private String position;
    private String description;
    private int availableStatus;
    private String imageUrl;
    private Date createdAt;
}
