package com.fotonhanh.model.statistic;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationStatsResponse {
    private long totalUsers;
    private long totalPhotographers;
    private long activeUsers;
    private LocalDateTime generatedAt = LocalDateTime.now();

    // Cấu trúc cây: Province → District → Ward → Count
    private List<ProvinceNode> provinces;

    @Getter @Setter
    public static class ProvinceNode {
        private String province;
        private long count;
        private List<DistrictNode> districts;

        public ProvinceNode(String province) {
            this.province = province != null && !province.isBlank() ? province : "Không xác định";
            this.districts = new ArrayList<>();
        }
    }

    @Getter @Setter
    public static class DistrictNode {
        private String district;
        private long count;
        private List<WardNode> wards;

        public DistrictNode(String district) {
            this.district = district != null && !district.isBlank() ? district : "Không xác định";
            this.wards = new ArrayList<>();
        }
    }

    @Getter
    @Setter
    public static class WardNode {
        private String ward;
        private long count;

        public WardNode(String ward, long count) {
            this.ward = ward != null && !ward.isBlank() ? ward : "Không xác định";
            this.count = count;
        }
    }
}
