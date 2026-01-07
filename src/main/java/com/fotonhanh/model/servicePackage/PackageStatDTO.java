package com.fotonhanh.model.servicePackage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PackageStatDTO {
    private Long packageId;
    private String packageName;
    private String categoryName;
    private Long totalBookings;
    private Long totalRevenue;
    private Long activeCount;
    private Long categoryId;
    private Long packageCount;

    public PackageStatDTO(Long categoryId, String categoryName, Long packageCount, Long totalRevenue) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.packageCount = packageCount;
        this.totalRevenue = totalRevenue;
    }

    public PackageStatDTO(Long packageId, String packageName, String categoryName, Long totalBookings, Long totalRevenue, Long activeCount) {
        this.packageId = packageId;
        this.packageName = packageName;
        this.categoryName = categoryName;
        this.totalBookings = totalBookings;
        this.totalRevenue = totalRevenue;
        this.activeCount = activeCount;
    }
}