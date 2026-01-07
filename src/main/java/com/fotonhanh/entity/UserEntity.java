package com.fotonhanh.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fotonhanh.constant.RoleType;
import com.fotonhanh.util.DoubleEncryptor;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    private String fullName;

    @Column(name = "enabled")
    private Boolean enabled;

    @Column(unique = true)
    private String email;

    private String phone;
    @Column(nullable = true)
    private String password;

    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;
    @CreatedBy
    private String createdBy;
    @LastModifiedBy
    private String updatedBy;
    // N-N với RoleEntity qua bảng user_roles
    @ManyToMany
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<RoleEntity> roles = new HashSet<>();
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonBackReference
    private BusinessProfileEntity businessProfile;

    // 1-N: User có thể làm customer cho nhiều booking
    @OneToMany(mappedBy = "customer")
    @JsonBackReference
    private Set<BookingEntity> bookings = new HashSet<>();

    // 1-N: Notification
    @OneToMany(mappedBy = "user")
    @JsonBackReference
    private Set<NotificationEntity> notifications = new HashSet<>();

    @Column(name = "account_balance")
    @Convert(converter = DoubleEncryptor.class)
    private Double accountBalance;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("customer-reviews")
    private Set<ReviewEntity> reviewsWritten = new HashSet<>();

    public boolean hasRole(RoleType roleType) {
        if (this.roles == null || this.roles.isEmpty()) {
            return false;
        }
        return this.roles.stream()
                .anyMatch(role -> role.getName().equals(roleType.name()));
    }

    public boolean isStudio() {
        return hasRole(RoleType.ROLE_STUDIO);
    }
}