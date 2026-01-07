package com.fotonhanh.service;

import com.fotonhanh.entity.TransactionEntity;
import com.fotonhanh.model.servicePackage.PackageStatDTO;
import com.fotonhanh.model.servicePackage.TimeBasedStatDTO;
import com.fotonhanh.model.statistic.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

public interface StatisticsService {
    LocationStatsResponse getPhotographerStatsByLocation();
    LocationSearchStatsResponse searchStatsByLocation(
            String province,
            String district,
            String ward);
    List<TimeBasedStatDTO> getTimeSeriesStats(String startDateStr, String endDateStr, String granularity);
    List<PackageStatDTO> getStatsByCategory();
    Page<PackageStatDTO> getPackagePerformance( Long categoryId, Integer status, String searchKeyword, Pageable pageable);
    TransactionStatOverviewDTO getOverview(TransactionFilterRequest filter);
    List<TransactionTimeSeriesDTO> getTimeSeries(TransactionFilterRequest filter);
    List<PaymentMethodStatDTO> getPaymentMethodStats(TransactionFilterRequest filter);
    Page<TransactionEntity> searchTransactions(TransactionFilterRequest filter, Pageable pageable);
}
