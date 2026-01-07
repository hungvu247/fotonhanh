package com.fotonhanh.model.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ScheduleResponseDTO {

    private Long id;

    private Date startDateTime;

    private Date endDateTime;

    private int availableStatus;

    private Date createdAt;

    private Date updatedAt;
}

