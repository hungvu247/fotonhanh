package com.fotonhanh.model.statistic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationSearchStatsResponse {
    private String searchedProvince;
    private String searchedDistrict;
    private String searchedWard;

    private long totalUsersInArea;
    private long totalPhotographersInArea;
    private long activeUsersInArea;

    private LocalDateTime generatedAt = LocalDateTime.now();
}