package com.fotonhanh.entity;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "extra_services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExtraServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long extraServiceId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false)
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id", nullable = false)
    private BusinessProfileEntity businessProfile;

    @ManyToMany(mappedBy = "selectedExtraServices", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<BookingEntity> bookings = new HashSet<>();

    @ManyToMany(mappedBy = "selectedExtraServices", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<BookingEntity> serviceCarts = new HashSet<>();

    @OneToMany(mappedBy = "extraService", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<ExtraServiceImageEntity> images = new ArrayList<>();
    @ManyToMany(mappedBy = "includedExtraServices", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<ServicePackageEntity> servicePackages = new HashSet<>();
}