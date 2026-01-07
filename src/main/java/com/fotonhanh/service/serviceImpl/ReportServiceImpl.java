package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.report.BookingDetailDto;
import com.fotonhanh.model.report.BookingReportByBPDto;
import com.fotonhanh.model.report.BookingReportByDayDto;
import com.fotonhanh.model.report.LoyalCustomerDto;
import com.fotonhanh.repository.BookingReportRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.ReportService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.apache.commons.collections4.MapUtils.getLongValue;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ReportServiceImpl implements ReportService {

    private final BookingReportRepository reportRepo;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;


    private <T> List<T> nullIfEmpty(List<T> list) {
        return (list == null || list.isEmpty()) ? null : list;
    }

    private Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof BigInteger) return ((BigInteger) v).longValue();
        if (v instanceof BigDecimal) return ((BigDecimal) v).longValue();
        if (v instanceof Number) return ((Number) v).longValue();
        if (v instanceof String) {
            try {
                return Long.parseLong((String) v);
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).intValue();
        if (v instanceof String) {
            try {
                return Integer.parseInt((String) v);
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private Date toDate(Object v) {
        if (v == null) return null;
        if (v instanceof Timestamp) return new Date(((Timestamp) v).getTime());
        if (v instanceof java.sql.Date) return new Date(((java.sql.Date) v).getTime());
        if (v instanceof java.util.Date) return (Date) v;
        if (v instanceof Instant) return Date.from((Instant) v);
        return null;
    }


    private UserEntity getUserFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null) {
            throw new IllegalArgumentException("Token không hợp lệ hoặc hết hạn");
        }
        UserEntity user = userRepository.findByUsername(username).or(() -> userRepository.findByEmail(username)).orElseThrow(() -> new RuntimeException("User not found with identifier: " + username));
        return user;
    }

    private boolean hasRole(UserEntity user, String roleName) {
        return user.getRoles().stream().anyMatch(r -> roleName.equals(r.getName()));
    }


    private List<Long> getEffectiveBusinessProfileIds(UserEntity user, List<Long> requestedIds) {
        boolean isAdmin = hasRole(user, "ROLE_ADMIN");
        boolean isStudio = hasRole(user, "ROLE_STUDIO");
        boolean isPhotographer = hasRole(user, "ROLE_PHOTOGRAPHER");

        if (!isAdmin && !(isStudio || isPhotographer)) {
            throw new AccessDeniedException("Bạn không có quyền truy cập báo cáo này.");
        }

        if (isAdmin) {
            // Admin được quyền lọc theo danh sách gửi lên, hoặc null (xem hết)
            return requestedIds;
        } else {
            // Studio/Photographer chỉ xem được của chính mình
            return Collections.singletonList(user.getId());
        }
    }



    @Override
    public List<BookingReportByBPDto> getBookingReportByBusinessProfile(Date fromDate, Date toDate, List<Integer> statuses, List<Integer> paymentStatuses, List<Integer> typesOfRequest, List<Long> businessProfileIds, String token) {
        UserEntity user = getUserFromToken(token);
        List<Long> effectiveBpIds = getEffectiveBusinessProfileIds(user, businessProfileIds);

        var rows = reportRepo.rawReportByBusinessProfile(fromDate, toDate, nullIfEmpty(statuses), nullIfEmpty(paymentStatuses), nullIfEmpty(typesOfRequest), nullIfEmpty(effectiveBpIds));

        return rows.stream().map(r -> BookingReportByBPDto.builder().businessProfileId(((Number) r[0]).longValue()).businessProfileName((String) r[1]).totalBookings(((Number) r[2]).longValue()).pending(((Number) r[3]).longValue()).confirmed(((Number) r[4]).longValue()).canceled(((Number) r[5]).longValue()).completed(((Number) r[6]).longValue()).rejected(((Number) r[7]).longValue()).firstSchedule((Date) r[8]).lastSchedule((Date) r[9]).totalRevenue(toLong(r[10])).completedRevenue(toLong(r[11])).shootDone(((Number) r[12]).longValue()).waitPayFull(((Number) r[13]).longValue()).build()).collect(Collectors.toList());
    }

    @Override
    public List<BookingReportByDayDto> getBookingReportByDay(Date fromDate, Date toDate, List<Integer> statuses, List<Integer> paymentStatuses, List<Integer> typesOfRequest, List<Long> businessProfileIds, String token) {
        UserEntity user = getUserFromToken(token);
        List<Long> effectiveBpIds = getEffectiveBusinessProfileIds(user, businessProfileIds);

        var rows = reportRepo.rawReportByDay(fromDate, toDate, nullIfEmpty(statuses), nullIfEmpty(paymentStatuses), nullIfEmpty(typesOfRequest), nullIfEmpty(effectiveBpIds));

        return rows.stream().map(r -> BookingReportByDayDto.builder().day(((java.sql.Date) r[0]).toLocalDate()).totalBookings(((Number) r[1]).longValue()).pending(((Number) r[2]).longValue()).confirmed(((Number) r[3]).longValue()).canceled(((Number) r[4]).longValue()).completed(((Number) r[5]).longValue()).rejected(((Number) r[6]).longValue()).totalRevenue(toLong(r[7])).completedRevenue(toLong(r[8])).shootDone(((Number) r[9]).longValue()).waitPayFull(((Number) r[10]).longValue()).build()).collect(Collectors.toList());
    }

    @Override
    public List<BookingDetailDto> getBookingDetailsByDay(String targetDate, // YYYY-MM-DD
                                                         Date fromDate, Date toDate, List<Integer> statuses, List<Integer> paymentStatuses, String token) {
        UserEntity user = getUserFromToken(token);


        if (!hasRole(user, "ROLE_STUDIO") && !hasRole(user, "ROLE_PHOTOGRAPHER") && !hasRole(user, "ROLE_ADMIN")) {
            throw new AccessDeniedException("Chỉ Studio hoặc Photographer mới có quyền xem chi tiết booking.");
        }


        Long businessProfileId = user.getId();

        List<Map<String, Object>> rows = reportRepo.findDetailedBookingsByDay(businessProfileId, targetDate, fromDate, toDate, nullIfEmpty(statuses), nullIfEmpty(paymentStatuses));

        return rows.stream().map(r -> BookingDetailDto.builder().bookingId(toLong(r.get("bookingId"))).customerName((String) r.get("customerName")).servicePackageName((String) r.get("servicePackageName")).servicePackageTypeName((String) r.get("servicePackageTypeName")).bookingCreatedAt(toDate(r.get("bookingCreatedAt"))).scheduleStartDate(toDate(r.get("scheduleStartDate"))).status(toInt(r.get("status"))).totalPrice(toLong(r.get("totalPrice"))).build()).collect(Collectors.toList());
    }

    @Override
    public List<LoyalCustomerDto> getTopLoyalCustomers(Date fromDate, Date toDate, String token) {
        UserEntity user = getUserFromToken(token);

        if (!hasRole(user, "ROLE_STUDIO") && !hasRole(user, "ROLE_PHOTOGRAPHER") && !hasRole(user, "ROLE_ADMIN")) {
            throw new AccessDeniedException("Forbidden: Chỉ đối tác mới xem được khách hàng thân thiết.");
        }

        Long businessProfileId = user.getId();

        List<Map<String, Object>> rows = reportRepo.findTopLoyalCustomers(businessProfileId, fromDate, toDate);

        return rows.stream().map(r -> LoyalCustomerDto.builder().customerId(getLongValue(r, "customerId")).customerName((String) r.get("customerName")).bookingCount(getLongValue(r, "bookingCount")).totalRevenue(getLongValue(r, "totalRevenue")).build()).collect(Collectors.toList());
    }
}