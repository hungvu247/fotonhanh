package com.fotonhanh.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fotonhanh.constant.ApprovalStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.*;

@Entity
@Table(name = "service_packages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ServicePackageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long packageId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false)
    private Long deposit = 0L;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    private Integer numberOfPhotos;

    @Enumerated(EnumType.STRING)
    @Column(name = "turnaround_time", length = 20)
    private TurnaroundTime turnaroundTime;
    @Column(name = "custom_turnaround_time_text")
    private String customTurnaroundTimeText;

    @Column(columnDefinition = "TEXT")
    private String scopeOfWork;



    @Column(name = "max_participants", length = 50)
    private String maxParticipants;

    @Column(nullable = false)
    private Boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 20)
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    @Column(name = "approved_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date approvedAt;

    @Column(name = "approved_by", length = 255)
    private String approvedBy;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @CreatedDate
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_request_at")
    private Date lastRequestAt;
    @LastModifiedDate
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    @CreatedBy
    private String createdBy;

    @LastModifiedBy
    private String updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private TypeServicePackageEntity typeServicePackage;

    @OneToMany(mappedBy = "servicePackage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private Set<BookingEntity> bookings;
    @OneToMany(mappedBy = "servicePackage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<ServicePackageImageEntity> images = new ArrayList<>();
    @OneToMany(mappedBy = "servicePackage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServiceCartEntity> serviceCartEntries = new ArrayList<>();
    public enum TurnaroundTime { SAME_DAY, TWO_DAYS, ONE_WEEK, TWO_WEEKS, CUSTOM }

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "service_package_extra_services",
            joinColumns = @JoinColumn(name = "package_id"),
            inverseJoinColumns = @JoinColumn(name = "extra_service_id")
    )
    private Set<ExtraServiceEntity> includedExtraServices = new HashSet<>();


    @ManyToOne
    @JoinColumn(name = "category_id")
    private CategoryEntity category;
}
