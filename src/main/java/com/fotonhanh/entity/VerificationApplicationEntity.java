package com.fotonhanh.entity;

import com.fotonhanh.constant.ApplicationStatus;
import com.fotonhanh.constant.RoleType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "verification_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class VerificationApplicationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer status = ApplicationStatus.PENDING.getValue();
    // Link to user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_type", nullable = false)
    private RoleType applicationType;

    // Form basic
    @Column(name = "full_name")
    private String fullName;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "portfolio_url", length = 500)
    private String portfolioUrl;

    @Column(columnDefinition = "TEXT")
    private String bio;

    // Contact address
    @Column(name = "province", length = 100)
    private String province;

    @Column(name = "district", length = 100)
    private String district;

    @Column(name = "ward", length = 100)
    private String ward;

    @Column(name = "address", length = 255)
    private String address;

    // Studio-specific
    @Column(name = "studio_name", length = 255)
    private String studioName;

    @Column(name = "website", length = 500)
    private String website;

    @Column(name = "facebook", length = 500)
    private String facebook;

    @Column(name = "instagram", length = 500)
    private String instagram;

    @Column(name = "tiktok", length = 500)
    private String tiktok;

    @Column(name = "license_number", length = 100)
    private String licenseNumber;

    @Column(name = "license_file_url", length = 500)
    private String licenseFileUrl;

    // Branch locations as JSON string
    @Column(name = "branches_json", columnDefinition = "TEXT")
    private String branchesJson;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApplicationFileEntity> files = new ArrayList<>();

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    // Auditing
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

