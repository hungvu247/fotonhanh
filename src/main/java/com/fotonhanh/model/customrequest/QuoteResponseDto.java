package com.fotonhanh.model.customrequest;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteResponseDto {
    private Long id;
    private Double price;
    private Double deposit;
    private Integer numberOfPhotos;
    private Integer durationMinutes;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm", timezone = "Asia/Ho_Chi_Minh")
    private Date turnaroundTime;
    private String note;
    private String createdBy;
    private Date createdAt;
}

