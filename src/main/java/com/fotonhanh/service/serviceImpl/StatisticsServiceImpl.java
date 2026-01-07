package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.TransactionEntity;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.servicePackage.PackageStatDTO;
import com.fotonhanh.model.servicePackage.TimeBasedStatDTO;
import com.fotonhanh.model.statistic.*;
import com.fotonhanh.repository.*;
import com.fotonhanh.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class StatisticsServiceImpl implements StatisticsService {
    private final BusinessProfileRepository businessProfileRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final ServicePackageRepository servicePackageRepository;
    private final TransactionRepository transactionRepository;


    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Mới
    private static final DateTimeFormatter YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy");     // Mới

    @Override
    public LocationStatsResponse getPhotographerStatsByLocation() {
        LocationStatsResponse response = new LocationStatsResponse();

        response.setTotalUsers(userRepository.count());
        response.setActiveUsers(userRepository.countByEnabledTrue());
        response.setTotalPhotographers(userRepository.countBusinessUsers());

        List<BusinessProfileRepository.LocationRawProjection> raw =
                businessProfileRepository.countPhotographersByLocation();

        // Xây dựng cây phân cấp
        Map<String, LocationStatsResponse.ProvinceNode> provinceMap = new LinkedHashMap<>();

        for (var row : raw) {
            String province = row.getProvince();
            String district = row.getDistrict();
            String ward = row.getWard();
            long count = row.getCnt() != null ? row.getCnt() : 0;

            // Province
            LocationStatsResponse.ProvinceNode pNode = provinceMap.computeIfAbsent(
                    province, LocationStatsResponse.ProvinceNode::new);

            pNode.setCount(pNode.getCount() + count);

            // District
            LocationStatsResponse.DistrictNode dNode = pNode.getDistricts().stream()
                    .filter(d -> Objects.equals(d.getDistrict(), district))
                    .findFirst()
                    .orElse(null);

            if (dNode == null) {
                dNode = new LocationStatsResponse.DistrictNode(district);
                pNode.getDistricts().add(dNode);
            }
            dNode.setCount(dNode.getCount() + count);

            // Ward
            LocationStatsResponse.WardNode wNode = new LocationStatsResponse.WardNode(ward, count);
            dNode.getWards().add(wNode);
        }

        provinceMap.values().forEach(p -> {
            p.getDistricts().sort(Comparator.comparingLong(LocationStatsResponse.DistrictNode::getCount).reversed());
            p.getDistricts().forEach(d ->
                    d.getWards().sort(Comparator.comparingLong(LocationStatsResponse.WardNode::getCount).reversed())
            );
        });

        List<LocationStatsResponse.ProvinceNode> sortedProvinces = provinceMap.values().stream()
                .sorted(Comparator.comparingLong(LocationStatsResponse.ProvinceNode::getCount).reversed())
                .collect(Collectors.toList());

        response.setProvinces(sortedProvinces);
        return response;
    }

    @Override
    public LocationSearchStatsResponse searchStatsByLocation(
            String province,
            String district,
            String ward) {

        province = StringUtils.hasText(province) ? province.trim() : null;
        district = StringUtils.hasText(district) ? district.trim() : null;
        ward     = StringUtils.hasText(ward)     ? ward.trim() : null;

        if (province == null && district == null && ward == null) {
            throw new BusinessException("Không tìm thấy địa chỉ phù hợp");
        }

        LocationSearchStatsResponse resp = new LocationSearchStatsResponse();
        resp.setSearchedProvince(province);
        resp.setSearchedDistrict(district);
        resp.setSearchedWard(ward);

        resp.setTotalPhotographersInArea(
                businessProfileRepository.countTotalPhotographersInArea(province, district, ward));
        resp.setActiveUsersInArea(
                businessProfileRepository.countActivePhotographersInArea(province, district, ward));

        long totalUsers = businessProfileRepository.countTotalUsersInLocationArea(province, district, ward);
        long activeUsers = businessProfileRepository.countActiveUsersInLocationArea(province, district, ward);

        resp.setTotalUsersInArea(totalUsers);

        return resp;
    }

    @Override
    public List<TimeBasedStatDTO> getTimeSeriesStats(String startDateStr, String endDateStr, String granularity) {
        // Định nghĩa formatter ngay trong hàm để đảm bảo tính sẵn sàng
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate startDateLocal = LocalDate.parse(startDateStr, formatter);
        LocalDate endDateLocal = LocalDate.parse(endDateStr, formatter);

        Date startDateUtil = Date.from(startDateLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());

        Date endDateUtil = Date.from(endDateLocal.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant());

        List<TimeBasedStatDTO> dbData;

        switch (granularity.toUpperCase()) {
            case "DAILY":
                dbData = servicePackageRepository.getTimeSeriesStatsDaily(startDateUtil, endDateUtil);
                break;
            case "YEARLY":
                dbData = servicePackageRepository.getTimeSeriesStatsYearly(startDateUtil, endDateUtil);
                break;
            case "MONTHLY":
            default:
                dbData = servicePackageRepository.getTimeSeriesStatsMonthly(startDateUtil, endDateUtil);
                break;
        }

        Map<String, TimeBasedStatDTO> dbDataMap = dbData.stream()
                .collect(Collectors.toMap(TimeBasedStatDTO::getTimePeriod, dto -> dto));

        List<TimeBasedStatDTO> mergedData = new ArrayList<>();

        LocalDate currentDay = startDateLocal;
        YearMonth currentMonth = YearMonth.from(startDateLocal);
        int currentYear = startDateLocal.getYear();

        if ("MONTHLY".equalsIgnoreCase(granularity)) {
            // --- LOGIC MONTHLY ---
            YearMonth startMonth = YearMonth.from(startDateLocal);
            YearMonth endMonth = YearMonth.from(endDateLocal);
            currentMonth = startMonth;

            while (!currentMonth.isAfter(endMonth)) {
                String periodKey = currentMonth.format(MONTH_FORMATTER); 

                if (dbDataMap.containsKey(periodKey)) {
                    mergedData.add(dbDataMap.get(periodKey));
                } else {
                    mergedData.add(new TimeBasedStatDTO(periodKey, 0L, 0L));
                }

                currentMonth = currentMonth.plusMonths(1);
            }

        } else if ("DAILY".equalsIgnoreCase(granularity)) {
            // --- LOGIC DAILY ---
            while (!currentDay.isAfter(endDateLocal)) {
                String periodKey = currentDay.format(DAY_FORMATTER); // <-- Dùng DAY_FORMATTER

                if (dbDataMap.containsKey(periodKey)) {
                    mergedData.add(dbDataMap.get(periodKey));
                } else {
                    mergedData.add(new TimeBasedStatDTO(periodKey, 0L, 0L));
                }

                currentDay = currentDay.plusDays(1);
            }

        } else if ("YEARLY".equalsIgnoreCase(granularity)) {
            // --- LOGIC YEARLY ---
            int endYear = endDateLocal.getYear();
            currentYear = startDateLocal.getYear();

            while (currentYear <= endYear) {
                String periodKey = String.valueOf(currentYear);

                if (dbDataMap.containsKey(periodKey)) {
                    mergedData.add(dbDataMap.get(periodKey));
                } else {
                    mergedData.add(new TimeBasedStatDTO(periodKey, 0L, 0L));
                }

                currentYear++;
            }
        }

        return mergedData;
    }

    @Override
    public List<PackageStatDTO> getStatsByCategory() {
        return servicePackageRepository.getStatsByCategories();
    }

    @Override
    public Page<PackageStatDTO> getPackagePerformance(Long categoryId, Integer status, String searchKeyword, Pageable pageable) {
        String processedKeyword = (searchKeyword != null && !searchKeyword.trim().isEmpty())
                ? searchKeyword.trim()
                : null;
        String sortField = pageable.getSort().stream().findFirst()
                .map(order -> order.getProperty()).orElse("packageId");
        // 2. Gọi hàm Repository
        return servicePackageRepository.getPackagePerformanceStats(
                categoryId,
                status,
                processedKeyword,
                sortField,
                pageable
        );
    }

    @Override
    public TransactionStatOverviewDTO getOverview(TransactionFilterRequest filter) {
        try {
            List<Object[]> result = transactionRepository.getTransactionOverviewRaw(
                    filter.getStartDate(),
                    filter.getEndDate(),
                    filter.getStatus(),
                    filter.getPaymentMethod()
            );

            Object[] row = result.isEmpty() ? new Object[]{0.0, 0L, 0L} : result.get(0);

            double totalRevenue = ((Number) row[0]).doubleValue();
            long totalTransactions = ((Number) row[1]).longValue();
            long successfulTransactions = ((Number) row[2]).longValue();

            double successRate = totalTransactions > 0
                    ? Math.round((double) successfulTransactions / totalTransactions * 10000.0) / 100.0
                    : 0.0;

            double avgValue = totalTransactions > 0 ? totalRevenue / totalTransactions : 0.0;

            return new TransactionStatOverviewDTO(
                    totalTransactions,
                    successfulTransactions,
                    successRate,
                    totalRevenue,
                    avgValue
            );

        } catch (Exception e) {
            log.error("Lỗi lấytoongrg quan giao dịch", e);
            return new TransactionStatOverviewDTO(0L, 0L, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public List<TransactionTimeSeriesDTO> getTimeSeries(TransactionFilterRequest filter) {
        // Xác định format theo granularity
        String format = switch (filter.getGranularity().toUpperCase()) {
            case "DAILY"  -> "%Y-%m-%d";
            case "YEARLY" -> "%Y";
            default       -> "%Y-%m";
        };

        // Lấy dữ liệu thực tế từ DB
        List<Object[]> raw = transactionRepository.getTimeSeriesStats(
                filter.getStartDate(),
                filter.getEndDate(),
                filter.getStatus(),
                filter.getPaymentMethod(),
                format
        );

        Map<String, TransactionTimeSeriesDTO> dataMap = raw.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0], // timePeriod
                        arr -> new TransactionTimeSeriesDTO(
                                (String) arr[0],
                                ((Number) arr[1]).longValue(),
                                ((Number) arr[2]).longValue(),
                                ((Number) arr[3]).doubleValue()
                        ),
                        (existing, replacement) -> existing
                ));

        List<TransactionTimeSeriesDTO> result = new ArrayList<>();

        LocalDate start = filter.getStartDate();
        LocalDate end = filter.getEndDate();

        if (start == null || end == null || start.isAfter(end)) {
            return result;
        }

        switch (filter.getGranularity().toUpperCase()) {
            case "DAILY" -> {
                LocalDate current = start;
                while (!current.isAfter(end)); {
                    String key = current.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    result.add(dataMap.getOrDefault(key,
                            new TransactionTimeSeriesDTO(key, 0L, 0L, 0.0)
                    ));
                    current = current.plusDays(1);
                }
            }

            case "MONTHLY" -> {
                YearMonth current = YearMonth.from(start);
                YearMonth endMonth = YearMonth.from(end);

                while (!current.isAfter(endMonth)) {
                    String key = current.format(DateTimeFormatter.ofPattern("yyyy-MM"));
                    result.add(dataMap.getOrDefault(key,
                            new TransactionTimeSeriesDTO(key, 0L, 0L, 0.0)
                    ));
                    current = current.plusMonths(1);
                }
            }

            case "YEARLY" -> {
                int currentYear = start.getYear();
                int endYear = end.getYear();

                while (currentYear <= endYear) {
                    String key = String.valueOf(currentYear);
                    result.add(dataMap.getOrDefault(key,
                            new TransactionTimeSeriesDTO(key, 0L, 0L, 0.0)
                    ));
                    currentYear++;
                }
            }

            default -> throw new BusinessException("Granularity không hợp lệ: " + filter.getGranularity());
        }

        return result;
    }

    @Override
    public List<PaymentMethodStatDTO> getPaymentMethodStats(TransactionFilterRequest filter) {
        List<Object[]> raw = transactionRepository.getPaymentMethodStats(
                filter.getStartDate(), filter.getEndDate(), filter.getStatus()
        );

        double totalAmount = raw.stream().mapToDouble(arr -> ((Number) arr[2]).doubleValue()).sum();

        return raw.stream().map(arr -> {
            double amount = ((Number) arr[2]).doubleValue();
            return new PaymentMethodStatDTO(
                    (String) arr[0],
                    ((Number) arr[1]).longValue(),
                    amount,
                    totalAmount > 0 ? Math.round(amount / totalAmount * 10000) / 100.0 : 0
            );
        }).toList();
    }

    @Override
    public Page<TransactionEntity> searchTransactions(TransactionFilterRequest filter, Pageable pageable) {
        return transactionRepository.searchTransactions(
                filter.getStartDate(), filter.getEndDate(),
                filter.getStatus(), filter.getPaymentMethod(),
                filter.getSearch(), pageable
        );
    }
}
