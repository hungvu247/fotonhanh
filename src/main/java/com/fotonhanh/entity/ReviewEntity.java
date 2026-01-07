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

@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)

public class ReviewEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    private Integer rating;
    private String comment;
    @Column(name = "updated_count")
    private Integer updatedCount = 0;
    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;
    @CreatedBy
    private String createdBy;
    @LastModifiedBy
    private String updatedBy;

    @OneToOne(fetch = FetchType.LAZY)
    @JsonBackReference("booking-review")
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private BookingEntity booking;


    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference("customer-reviews")
    @JoinColumn(name = "customer_id")
    private UserEntity customer;


    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference("business-reviews")
    @JoinColumn(name = "business_profile_id")
    private BusinessProfileEntity businessProfile;
}
