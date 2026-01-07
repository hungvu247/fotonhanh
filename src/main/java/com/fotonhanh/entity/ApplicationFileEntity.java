package com.fotonhanh.entity;

import com.fotonhanh.constant.FileType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "application_files")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationFileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id")
    private VerificationApplicationEntity application;

    @Column(nullable = false)
    private String fileUrl;

    private String originalName;

    private String contentType; // image/jpeg | application/pdf

    @Enumerated(EnumType.STRING)
    private FileType fileType; // IMAGE / PDF

    private Long fileSize;
}
