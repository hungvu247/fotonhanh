package com.fotonhanh.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fotonhanh.constant.VerificationLevel;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.*;

@Entity
@Table(name = "business_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class BusinessProfileEntity {

    @Id
    private Long userId; // dùng chung khóa chính với User

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")  // FK đến bảng users
    private UserEntity user;
    private String name;
    private String licenseNumber;
    private String portfolioIntro;
    private String district;
    private String province;
    private String ward;
    private String address;
    private String linkSocial;
    private String imageId;
    private String phone;
    private String website;
    private String facebook;
    private String instagram;
    private String tiktok;
    private String licenseFileUrl;


    private Boolean isVerified = false;
    private Date verifiedDate;
    private Double ratingAvg = 0.0;
    private Boolean status = true;


    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;
    @CreatedBy
    private String createdBy;
    @LastModifiedBy
    private String updatedBy;


    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private VerificationLevel verificationLevel = VerificationLevel.NONE;


    @OneToMany(mappedBy = "businessProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private Set<TypeServicePackageEntity> serviceTypes = new HashSet<>();


    @OneToMany(mappedBy = "businessProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private Set<BookingEntity> bookings = new HashSet<>();

    @OneToMany(mappedBy = "businessProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("business-reviews")
    private Set<ReviewEntity> reviews = new HashSet<>();

    @OneToMany(mappedBy = "businessProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private Set<AdminLogEntity> adminLogs = new HashSet<>();

    @OneToMany(mappedBy = "businessProfile", orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonBackReference
    private List<BusinessProfileImageEntity> images = new ArrayList<>();

    @OneToMany(mappedBy = "businessProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonBackReference
    private List<BusinessLocationEntity> locations = new ArrayList<>();


}
