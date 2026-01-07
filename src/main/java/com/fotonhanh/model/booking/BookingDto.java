package com.fotonhanh.model.booking;

import com.fotonhanh.entity.RoleEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.cart.ExtraServicePackageCartDTO;
import com.fotonhanh.repository.UserRepository;
import lombok.*;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingDto {
    private Long id;
    private Date createdAt;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;
    private String customerName;
    private String provideServiceName;
    private String businessProfileName;
    private Integer typeOfRequest;
    private Integer status;
    private Long totalPrice;
    private Long deposit;
    private String avatar;
    private Map<Integer, List<String>> links;
    private Boolean isPaidOffline;
    private Long reviewId;
    private Long servicePackageId;
    private List<String> roles;
    private Long providerServiceId;
    private Integer rating;
    private String comment;
    private List<ExtraServicePackageCartDTO> extraServicePackages;
    private Date startDate;
    private Date endDate;
    private String address;
    private Date shootDoneDate;
    private Boolean isConfirmShootDone;
    private ReviewBookingDetailDTO reviewBookingDetail;
    private String phoneNumber;
    public BookingDto(
            Long id,
            Date createdAt,
            Date updatedAt,
            String createdBy,
            String updatedBy,
            String customerName,
            String provideServiceName,
            String businessProfileName,
            Integer typeOfRequest,
            Integer status,
            Long totalPrice,
            Long deposit,
            String avatar,
            Boolean isPaidOffline,
            Long reviewId,
            Long servicePackageId,
            Long providerServiceId,
            Integer rating,
            String comment,
            Date startDate,
            Date endDate,
            String address,
            Date shootDoneDate,
            Boolean isConfirmShootDone,
            String phoneNumber
    ) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.customerName = customerName;
        this.provideServiceName = provideServiceName;
        this.businessProfileName = businessProfileName;
        this.typeOfRequest = typeOfRequest;
        this.status = status;
        this.totalPrice = totalPrice;
        this.deposit = deposit;
        this.avatar = avatar;
        this.isPaidOffline = isPaidOffline;
        this.reviewId = reviewId;
        this.servicePackageId = servicePackageId;
        this.providerServiceId = providerServiceId;
        this.rating = rating;
        this.comment = comment;
        this.startDate = startDate;
        this.endDate = endDate;
        this.address = address;
        this.shootDoneDate = shootDoneDate;
        this.isConfirmShootDone = isConfirmShootDone;
        this.phoneNumber = phoneNumber;
    }


    public BookingDto(
            Long id,
            Date createdAt,
            Date updatedAt,
            String createdBy,
            String updatedBy,
            String customerName,
            String provideServiceName,
            String businessProfileName,
            Integer typeOfRequest,
            Integer status,
            Long totalPrice,
            Long deposit,
            String avatar,
            Boolean isPaidOffline,
            Long reviewId,
            Long servicePackageId,
            Long providerServiceId,
            Date startDate,
            Date endDate,
            String address,
            Date shootDoneDate,
            Boolean isConfirmShootDone,
            String phoneNumber
    ) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.customerName = customerName;
        this.provideServiceName = provideServiceName;
        this.businessProfileName = businessProfileName;
        this.typeOfRequest = typeOfRequest;
        this.status = status;
        this.totalPrice = totalPrice;
        this.deposit = deposit;
        this.avatar = avatar;
        this.isPaidOffline = isPaidOffline;
        this.reviewId = reviewId;
        this.servicePackageId = servicePackageId;
        this.providerServiceId = providerServiceId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.address = address;
        this.shootDoneDate = shootDoneDate;
        this.isConfirmShootDone = isConfirmShootDone;
        this.phoneNumber = phoneNumber;
    }
    public void setRolesFromEntities(Set<RoleEntity> roleEntities) {
        if (roleEntities == null) {
            this.roles = java.util.Collections.emptyList();
            return;
        }

        this.roles = roleEntities.stream()
                .map(RoleEntity::getName)
                .collect(Collectors.toList());
    }
}