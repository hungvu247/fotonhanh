package com.fotonhanh.model.news;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryNewDto implements Serializable {

    private Long id;

    @NotBlank(message = "Tên danh mục không được để trống")
    @Size(max = 255, message = "Tên danh mục tối đa 255 ký tự")
    private String name;

    @Size(max = 100, message = "Slug tối đa 100 ký tự")
    private String slug;

    @Size(max = 65535, message = "Mô tả quá dài")
    private String description;

    private Integer displayOrder;

    @NotNull(message = "Trạng thái active là bắt buộc")
    private Boolean active;

    private Date createdAt;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;

    private Long newsCount;
}