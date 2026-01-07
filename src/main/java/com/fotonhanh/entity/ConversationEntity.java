package com.fotonhanh.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "conversations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long conversationId;

    @OneToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private BookingEntity booking;


    @Column(length = 255)
    private String title;

    @Column(name = "created_at", nullable = false)
    private Date createdAt = new Date();
}
