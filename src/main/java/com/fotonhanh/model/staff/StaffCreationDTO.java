package com.fotonhanh.model.staff;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffCreationDTO {

    @NotNull(message = "Tên nhân viên không được để trống!")
    @Max(255)
    private String staffName;

    @NotNull(message = "Vị trí không được để trống!")
    @Max(255)
    private String position;

    @Max(value = 500, message = "Ghi chú quá dài")
    private String description;

    @NotNull(message = "Ảnh không được để trống")
    private String imageUrl;
}
