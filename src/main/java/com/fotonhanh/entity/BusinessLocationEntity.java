package com.fotonhanh.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

@Entity
@Table(name = "business_locations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class BusinessLocationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id", referencedColumnName = "user_id")
    private BusinessProfileEntity businessProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"password", "roles", "locations"})
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    private String phone;
    private String province;
    private String district;
    private String ward;
    @Column(name = "address_line")
    private String addressLine;

    private Boolean primaryAddress = false;

    @LastModifiedDate
    private Date updatedAt;
}

