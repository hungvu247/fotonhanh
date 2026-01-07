package com.fotonhanh.model.customrequest;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ListCustomRequestDto {
    private String status;
    private Long photographerId;
    private Integer page;
    private Integer size;
    private Integer minDuration;
    private Integer maxDuration;
    private Integer minPhotos;
    private Integer maxPhotos;
    private java.util.Date fromDate;
    private java.util.Date toDate;
}
