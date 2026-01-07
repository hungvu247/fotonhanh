package com.fotonhanh.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "custom_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class CustomRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonBackReference
    private UserEntity customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "photographer_id", nullable = false)
    @JsonBackReference
    private BusinessProfileEntity photographer;

    @Column(length = 500)
    private String purpose;

    @Temporal(TemporalType.TIMESTAMP)
    private Date expectedDate;

    @Temporal(TemporalType.TIMESTAMP)
    private Date expectedEndDate;

    @Column(length = 500)
    private String location;

    private Integer durationMinutes;

    private Integer numberOfPhotos;

    @Column(columnDefinition = "TEXT")
    private String editingRequest;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(length = 50, nullable = false)
    private String status = "PENDING"; // PENDING, QUOTED, ACCEPTED, REJECTED, CANCELLED

    @Column(length = 1000)
    private String rejectReason;

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    @CreatedBy
    private String createdBy;

    @LastModifiedBy
    private String updatedBy;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<CustomQuoteEntity> quotes = new HashSet<>();
}

