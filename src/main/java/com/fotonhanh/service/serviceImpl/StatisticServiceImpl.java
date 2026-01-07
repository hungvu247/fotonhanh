package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.BookingStatus;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.statistic.CustomerPersonalStatisticDTO;
import com.fotonhanh.model.statistic.TopServiceDTO;
import com.fotonhanh.repository.BookingRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.StatisticService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class StatisticServiceImpl implements StatisticService {
    private final BookingRepository bookingRepository;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    @Override
    public CustomerPersonalStatisticDTO getMyStatistics(String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        Long totalSpent = bookingRepository.calculateMyTotalSpent(user.getId());

        Long totalBookings = bookingRepository.countMyTotalBookings(user.getId());

        Long completed = bookingRepository.countMyBookingByStatus(user.getId(), BookingStatus.COMPLETED.getValue());
        Long cancelled = bookingRepository.countMyBookingByStatus(user.getId(), BookingStatus.CANCELLED.getValue());
        Long rejected = bookingRepository.countMyBookingByStatus(user.getId(), BookingStatus.REJECT.getValue());

        Long processing = totalBookings - completed - cancelled - rejected;
        if (processing < 0) processing = 0L;

        Map<String, Long> statusMap = new HashMap<>();
        statusMap.put("Hoàn tất", completed);
        statusMap.put("Đã hủy", cancelled);
        statusMap.put("Đang xử lý", processing);

        List<TopServiceDTO> favorites = bookingRepository.findMyFavoriteService(user.getId(), PageRequest.of(0, 1));

        String favName = "Chưa có dữ liệu";
        Long favCount = 0L;

        if (!favorites.isEmpty()) {
            TopServiceDTO top = favorites.get(0);
            favName = top.getServiceName();
            favCount = top.getBookingCount();
        }

        return CustomerPersonalStatisticDTO.builder()
                .totalSpent(totalSpent)
                .totalBookings(totalBookings)
                .completedBookings(completed)
                .cancelledBookings(cancelled)
                .myBookingStatus(statusMap)
                .favoriteService(favName)
                .favoriteServiceCount(favCount)
                .build();
    }
}
