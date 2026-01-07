package com.fotonhanh.service;

import com.fotonhanh.model.statistic.CustomerPersonalStatisticDTO;

public interface StatisticService {
    CustomerPersonalStatisticDTO getMyStatistics(String token);
}
