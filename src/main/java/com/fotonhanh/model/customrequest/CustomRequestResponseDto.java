package com.fotonhanh.model.customrequest;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomRequestResponseDto {
    private Long id;
    private Long photographerId;
    private String photographerName;
    private String typeOfService;
    private String customerUsername;
    private String purpose;
    private Date expectedDate;
    private Date expectedEndDate;
    private String location;
    private Integer durationMinutes;
    private Integer numberOfPhotos;
    private String editingRequest;
    private String notes;
    private String status;
    private String rejectReason;
    private Date createdAt;
    private Date updatedAt;
    private List<QuoteResponseDto> quotes;
}

