package com.fotonhanh.model.statistic;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatsResponse {
    private long totalUsers;
    private long activeUsers;
    private long totalPhotographers; // hoặc studio
    private LocalDateTime generatedAt = LocalDateTime.now();

    private List<ProvinceStat> statsByProvince;

    // Inner class
    @Getter
    @Setter
    public static class ProvinceStat {
        private String province;
        private long userCount;

        public ProvinceStat(String province, Long count) {
            this.province = province != null ? province : "Không xác định";
            this.userCount = count != null ? count : 0;
        }
    }
}
