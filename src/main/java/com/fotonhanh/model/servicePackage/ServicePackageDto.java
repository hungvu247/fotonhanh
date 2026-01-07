package com.fotonhanh.model.servicePackage;

import com.fotonhanh.constant.ApprovalStatus;
import com.fotonhanh.model.BusinessLocationDTO;
import com.fotonhanh.model.ExtraServiceDTO;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServicePackageDto implements Serializable {
    private Long id;
    @NotNull(message = "Loại dịch vụ không được để trống")
    private Long typeId;

    @NotBlank(message = "Tên gói không được để trống")
    @Size(max = 255, message = "Tên gói tối đa 255 ký tự")
    private String name;

    @Size(max = 65535, message = "Mô tả quá dài")
    private String description;

    @NotNull(message = "Giá gói là bắt buộc")
    @PositiveOrZero(message = "Giá gói phải >= 0")
    private Long price;

    @NotNull(message = "Đặt cọc là bắt buộc")
    @PositiveOrZero(message = "Đặt cọc phải >= 0")
    private Long deposit;

    @NotNull(message = "Thời lượng (phút) là bắt buộc")
    @Min(value = 1, message = "Thời lượng phải >= 1 phút")
    private Integer durationMinutes;

    @Min(value = 0, message = "Số ảnh bàn giao phải >= 0")
    private Integer numberOfPhotos;


    @Pattern(regexp = "SAME_DAY|TWO_DAYS|ONE_WEEK|TWO_WEEKS|CUSTOM",
            message = "Ngày trả ảnh không hợp lệ")
    private String turnaroundTime;
    private String customTurnaroundTimeText;
    private String scopeOfWork;

    @Size(max = 100, message = "Thông tin số người tối đa không được quá 100 ký tự")
    private String maxParticipants;

    @NotNull(message = "Trạng thái active là bắt buộc")
    private Boolean active;
    private Long categoryId;
    private ApprovalStatus approvalStatus;
    private Date approvedAt;
    private String approvedBy;
    private String rejectionReason;
    private String businessProfileName;
    private String categoryName;
    private Date createdAt;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;
    private List<ServicePackageImageDto> images = new ArrayList<>();
    private Double avgRating;
    private Long reviewCount;
    private Long bookingCount;
    private Integer hotRank;
    private Date lastRequestAt;
    private Set<ExtraServiceDTO> includedExtraServices = new HashSet<>();
    private List<BusinessLocationDTO> locations = new ArrayList<>();
}
