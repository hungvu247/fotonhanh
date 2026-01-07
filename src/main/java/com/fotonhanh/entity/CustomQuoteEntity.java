package com.fotonhanh.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

@Entity
@Table(name = "custom_quotes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class CustomQuoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    @JsonBackReference
    private CustomRequestEntity request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id")
    @JsonBackReference
    private BusinessProfileEntity provider;

    private Double price;
    private Double deposit;
    private Integer numberOfPhotos;
    private Integer durationMinutes;

    @Temporal(TemporalType.TIMESTAMP)
    private Date turnaroundTime; // e.g. "3 days"

    @Column(columnDefinition = "TEXT")
    private String note;

    @CreatedDate
    private Date createdAt;

    @CreatedBy
    private String createdBy;
}

