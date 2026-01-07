package com.fotonhanh.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jdk.jfr.Description;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.*;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)

public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    // status: 1=PENDING, 2=CONFIRMED, 3=CANCELED, 4=COMPLETED
    private Integer status;
    @Column(name = "type_of_request")
    private Integer typeOfRequest;

    // payment_status: 1=PENDING, 2=PAID, 3=PARTIAL
    private Integer paymentStatus;
    @Column(name = "payment_type")
    private Integer paymentType;
    @Column(name = "start_schedule_date")
    private Date startScheduleDate;
    @Column(name = "end_schedule_date")
    private Date endScheduleDate;
    @Column(name = "shoot_done_date")
    private Date shootDoneDate;
    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;
    @CreatedBy
    private String createdBy;
    @LastModifiedBy
    private String updatedBy;
    // booking do 1 customer đặt
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private UserEntity customer;

    // booking chọn 1 service package
    //lưu thành list service package
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "package_id")
    @JsonManagedReference
    private ServicePackageEntity servicePackage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id") // tên cột FK rõ ràng hơn
    @JsonManagedReference
    private BusinessProfileEntity businessProfile;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductBookingEntity> productBooking = new ArrayList<>();


    @Column(name = "is_paid_offline")
    private Boolean isPaidOffline;

    @Column(name ="is_confirm_shoot_done")
    private Boolean isConfirmShootDone;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference("booking-review")
    private ReviewEntity review;


    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "address")
    private String address;

    @Column(name = "notes")
    private String notes;

    @Column(name = "cart_service_id")
    private Long cartServiceId;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "booking_extra_services",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "extra_service_id")
    )
    private Set<ExtraServiceEntity> selectedExtraServices = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "booking_vouchers",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "voucher_id")
    )
    private Set<VoucherEntity> vouchers = new HashSet<>();

    @Column(name = "deposit")
    @Description("Số tiền cọc thực sự của booking")
    private Long deposit;
    @Column(name = "total_price")
    @Description("Tổng số tiền thực sự của booking")
    private Long totalPrice;
}