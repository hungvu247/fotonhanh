package com.fotonhanh.model.news;

import jakarta.validation.constraints.*;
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
public class NewsDto implements Serializable {

    private Long newsId;

    @NotNull(message = "Danh mục không được để trống")
    private Long categoryId;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 500, message = "Tiêu đề tối đa 500 ký tự")
    private String title;

    @Size(max = 200, message = "Slug tối đa 200 ký tự")
    private String slug;

    @Size(max = 65535, message = "Tóm tắt quá dài")
    private String summary;

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    @Size(max = 255, message = "Tên tác giả tối đa 255 ký tự")
    private String author;

    @Size(max = 500, message = "URL ảnh đại diện tối đa 500 ký tự")
    private String thumbnailUrl;

    @Size(max = 500, message = "Tags tối đa 500 ký tự")
    private String tags;

    private Long viewCount;

    @NotNull(message = "Trạng thái xuất bản là bắt buộc")
    private Boolean published;

    private Date publishedAt;

    private Boolean featured;

    @Pattern(regexp = "DRAFT|PUBLISHED|ARCHIVED",
            message = "Trạng thái không hợp lệ")
    private String status;

    @Size(max = 255, message = "Meta title tối đa 255 ký tự")
    private String metaTitle;

    @Size(max = 500, message = "Meta description tối đa 500 ký tự")
    private String metaDescription;

    @Size(max = 500, message = "Meta keywords tối đa 500 ký tự")
    private String metaKeywords;

    private Date createdAt;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;

    private String categoryName;
}