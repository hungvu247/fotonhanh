package com.fotonhanh.model.customrequest;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CreateCustomRequestDto {
    private Long Id;
    private String purpose;
    private Date expectedDateTime;
    private Date expectedEndDateTime;
    private String location;
    private Integer durationMinutes;
    private Integer numberOfPhotos;
    private String editingRequest;
    private String notes;
    // client might send, but server uses token for identity
    private String customerUsername;
}

