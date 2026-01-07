package com.fotonhanh.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.math.BigDecimal; // Thêm nếu cần lưu giá
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "service_carts") // Tên bảng liên kết
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ServiceCartEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "package_id", nullable = false)
    private ServicePackageEntity servicePackage;

    @Column(name = "start_schedule_date", nullable = false)
    private Date startScheduleDate;

    @Column(name = "end_schedule_date", nullable = false)
    private Date endScheduleDate;
    @CreatedDate
    private Date createdAt;


    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "service_cart_extra_services",
            joinColumns = @JoinColumn(name = "service_cart_id"),
            inverseJoinColumns = @JoinColumn(name = "extra_service_id")
    )
    private Set<ExtraServiceEntity> selectedExtraServices = new HashSet<>();
}