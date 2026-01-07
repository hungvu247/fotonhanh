package com.fotonhanh.model.booking;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@NotNull
@Builder
public class ShootDoneRequest {
    private Long bookingId;
    private List<String> urls;
}
