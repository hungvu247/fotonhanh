package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.annotation.Permission;
import com.fotonhanh.constant.AuthMessage;
import com.fotonhanh.constant.AvailableStatus;
import com.fotonhanh.constant.RoleType;
import com.fotonhanh.constant.ScheduleMessage;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.RoleEntity;
import com.fotonhanh.entity.ScheduleEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.schedule.*;
import com.fotonhanh.repository.*;
import com.fotonhanh.service.ScheduleService;
import com.fotonhanh.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ServicePackageRepository servicePackageRepository;
    private final JwtUtil jwtUtil;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Override
    public ScheduleResponseDTO createSchedule(ScheduleCreateDTO scheduleCreateDTO, String token) {

        if(scheduleCreateDTO.getAvailableStatus() == AvailableStatus.REST.getValue()) {
            validateScheduleDates(scheduleCreateDTO.getStartDateTime(), scheduleCreateDTO.getEndDateTime(),true);
        } else {
            validateScheduleDates(scheduleCreateDTO.getStartDateTime(), scheduleCreateDTO.getEndDateTime(),false);
        }

        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity userEntity = userRepository.getFirstByUsername(username);
        //checkUserRoles(userEntity);

        validateNoOverlap(userEntity.getId(), scheduleCreateDTO.getStartDateTime(), scheduleCreateDTO.getEndDateTime());

        ScheduleEntity scheduleEntity = new ScheduleEntity();
        scheduleEntity.setBusinessProfileEntity(userEntity.getBusinessProfile());
        log.info("start date time {}", scheduleCreateDTO.getStartDateTime().toString());
        log.info("End date time {}", scheduleCreateDTO.getEndDateTime().toString());
        scheduleEntity.setStartDateTime((Date) scheduleCreateDTO.getStartDateTime());
        scheduleEntity.setEndDateTime(scheduleCreateDTO.getEndDateTime());
        //scheduleEntity.setServicePackageId(scheduleCreateDTO.getServicePackageId());
        scheduleEntity.setAvailableStatus(scheduleCreateDTO.getAvailableStatus());

        ScheduleEntity savedSchedule = scheduleRepository.save(scheduleEntity);

        return mapToResponseDTO(savedSchedule);
    }

    private void validateScheduleDates(Date startDateTime, Date endDateTime, boolean isSetRestStatus) {
        Date currentTime = new Date();
        if(!isSetRestStatus) {
            if (startDateTime.after(endDateTime) || startDateTime.equals(endDateTime)) {
                // Ném BusinessException với mã lỗi 400 (Bad Request)
                throw new BusinessException("Thời gian bắt đầu phải trước thời gian kết thúc.");
            }
            if (startDateTime.before(currentTime)) {
                throw new BusinessException("Lịch trình không thể được đặt trong quá khứ.");
            }
        }
    }

    private void validateScheduleDatesForUpdate(Date startDateTime, Date endDateTime, Date oldStartDateTime) {
        Date currentTime = new Date();

        if (startDateTime.after(endDateTime) || startDateTime.equals(endDateTime)) {
            throw new BusinessException("Thời gian bắt đầu phải trước thời gian kết thúc.");
        }

        if (startDateTime.before(currentTime) && startDateTime.compareTo(oldStartDateTime) != 0) {
            throw new BusinessException("Không thể cập nhật thời gian bắt đầu về quá khứ.");
        }
    }

    private void validateNoOverlap(Long providerId, Date newStart, Date newEnd) {
        int activeStatus = AvailableStatus.WORK.getValue();

        List<ScheduleEntity> overlappingSchedules = scheduleRepository.findOverlappingSchedules(
                providerId,
                activeStatus,
                newStart,
                newEnd
        );

        if (!overlappingSchedules.isEmpty()) {
            ScheduleEntity conflictSchedule = overlappingSchedules.get(0);

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

            String conflictStart = dateFormat.format(conflictSchedule.getStartDateTime());
            String conflictEnd = dateFormat.format(conflictSchedule.getEndDateTime());

            throw new BusinessException(
                    String.format("Đã trùng với lịch có sẵn: từ %s đến %s", conflictStart, conflictEnd)
            );
        }
    }

    @Override
    public ScheduleResponseDTO updateSchedule(ScheduleCreateDTO scheduleCreateDTO, Long scheduleId, String token) {

        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity userEntity = userRepository.getFirstByUsername(username);
        if (userEntity == null || userEntity.getBusinessProfile() == null) {
            throw new BusinessException(AuthMessage.USER_NOT_FOUND.getMessage());
        }
        //checkUserRoles(userEntity);
        Long requesterProfileId = userEntity.getId();
        ScheduleEntity existingSchedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new BusinessException(ScheduleMessage.NOT_FOUND.getMessage()));

        Long ownerProfileId = existingSchedule.getBusinessProfileEntity().getUserId(); // Giả định BusinessProfileEntity có getId()

        Date newStart = scheduleCreateDTO.getStartDateTime();
        Date newEnd = scheduleCreateDTO.getEndDateTime();

        Date oldStart = existingSchedule.getStartDateTime();
        validateScheduleDatesForUpdate(newStart, newEnd, oldStart);

        if (!Objects.equals(requesterProfileId, ownerProfileId)) {
            throw new BusinessException(ScheduleMessage.PERMISSION_ACCESS.getMessage());
        }

        existingSchedule.setStartDateTime(scheduleCreateDTO.getStartDateTime());
        existingSchedule.setEndDateTime(scheduleCreateDTO.getEndDateTime());
        //existingSchedule.setServicePackageId(scheduleCreateDTO.getServicePackageId());
        existingSchedule.setAvailableStatus(scheduleCreateDTO.getAvailableStatus());

        ScheduleEntity updatedSchedule = scheduleRepository.save(existingSchedule);

        return mapToResponseDTO(updatedSchedule);
    }

    @Override
    public List<ScheduleResponseDTO> getAllByServicePackage(Long servicePackageId) {
        UserEntity  userEntity = scheduleRepository.findOwnerByPackageId(servicePackageId);
        if (userEntity == null || userEntity.getBusinessProfile() == null) {
            throw new BusinessException(AuthMessage.USER_NOT_FOUND.getMessage());
        }
        List<ScheduleProjection> projections =  scheduleRepository.getAllByProvider(userEntity.getId());
        return projections.stream().map(p -> ScheduleResponseDTO.builder()
                .id(p.getId())
                .startDateTime(p.getStartDateTime())
                .endDateTime(p.getEndDateTime())
                .availableStatus(p.getAvailableStatus() != null ? p.getAvailableStatus() : 2) // Default status nếu null
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public List<ScheduleResponseDTO> getAllByProvider(String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity userEntity = userRepository.getFirstByUsername(username);
        if (userEntity == null || userEntity.getBusinessProfile() == null) {
            throw new BusinessException(AuthMessage.USER_NOT_FOUND.getMessage());
        }

        List<ScheduleProjection> projections = scheduleRepository.getAllByProvider(userEntity.getId());
        return projections.stream().map(p -> ScheduleResponseDTO.builder()
                .id(p.getId())
                .startDateTime(p.getStartDateTime())
                .endDateTime(p.getEndDateTime())
                .availableStatus(p.getAvailableStatus() != null ? p.getAvailableStatus() : 2) // Default status nếu null
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public List<ScheduleResponseDTO> getAllByProviderId(Long providerId) {
        UserEntity userEntity = userRepository.findById(providerId)
                .orElseThrow(() -> new BusinessException(AuthMessage.USER_NOT_FOUND.getMessage()));

        Set<String> roleNames = userEntity.getRoles().stream()
                .map(RoleEntity::getName)
                .collect(Collectors.toSet());

        List<ScheduleProjection> projections;

        if(roleNames.contains(RoleType.ROLE_PHOTOGRAPHER.name())) {
            projections = scheduleRepository.getAllByProvider(userEntity.getId());
        } else {
            projections = scheduleRepository.getAllByProviderForStudio(userEntity.getId());
        }
        return projections.stream().map(p -> ScheduleResponseDTO.builder()
                .id(p.getId())
                .startDateTime(p.getStartDateTime())
                .endDateTime(p.getEndDateTime())
                .availableStatus(p.getAvailableStatus() != null ? p.getAvailableStatus() : 2) // Default status nếu null
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public ScheduleResponseDTO changeToWorkStatus(Long scheduleId ) {
        ScheduleEntity scheduleEntity = scheduleRepository.changeToAvailableStatus(scheduleId, AvailableStatus.WORK.getValue());
        return mapToResponseDTO(scheduleEntity);
    }

    @Override
    public ScheduleResponseDTO changeToRestStatus(Long scheduleId ) {
        ScheduleEntity scheduleEntity = scheduleRepository.changeToAvailableStatus(scheduleId, AvailableStatus.REST.getValue());
        return mapToResponseDTO(scheduleEntity);
    }

    @Override
    @Transactional // Đảm bảo toàn vẹn dữ liệu
    public ScheduleResponseDTO setRestStatus(ScheduleStatusRequestDTO request, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        BusinessProfileEntity provider = user.getBusinessProfile();

        ScheduleEntity scheduleEntity;

        if (request.getScheduleId() != null) {
            scheduleEntity = scheduleRepository.findById(request.getScheduleId())
                    .orElseThrow(() -> new BusinessException("Không tìm thấy lịch!"));

            scheduleEntity.setAvailableStatus(AvailableStatus.REST.getValue());
        } else {
            log.info("Target date {}", request.getTargetDate().toString());
            LocalDate target = request.getTargetDate();
            ZoneId vnZone = ZoneId.of("Asia/Ho_Chi_Minh");

            LocalDateTime startLdt = target.atStartOfDay();
            Date startOfDay = Date.from(startLdt.atZone(vnZone).toInstant());

            LocalDateTime endLdt = target.atTime(23, 59, 59, 999_000_000);
            Date endOfDay = Date.from(endLdt.atZone(vnZone).toInstant());

            scheduleEntity = new ScheduleEntity();
            scheduleEntity.setBusinessProfileEntity(provider);
            scheduleEntity.setStartDateTime(startOfDay);
            scheduleEntity.setEndDateTime(endOfDay);
            scheduleEntity.setAvailableStatus(AvailableStatus.REST.getValue());

        }

        ScheduleEntity savedSchedule = scheduleRepository.save(scheduleEntity);
        return mapToResponseDTO(savedSchedule);
    }

    @Override
    @Transactional
    public ScheduleResponseDTO changeToWorkStatusWithLogic(ScheduleStatusRequestDTO requestDTO) {
        ScheduleEntity entity = scheduleRepository.findById(requestDTO.getScheduleId())
                .orElseThrow(() -> new BusinessException(ScheduleMessage.NOT_FOUND.getMessage()));

        if (entity.getAvailableStatus() != 1) {
            int updatedRows = scheduleRepository.updateAvailableStatusById(requestDTO.getScheduleId(), 2);
            if (updatedRows == 0) {
                throw new BusinessException("Failed to update status for scheduleId: " + requestDTO.getScheduleId());
            }
            entity = scheduleRepository.findById(requestDTO.getScheduleId()).orElseThrow();
        } else {
            ZoneId vnZone = ZoneId.of("Asia/Ho_Chi_Minh");

            ZonedDateTime startZdt = entity.getStartDateTime().toInstant().atZone(vnZone);
            ZonedDateTime endZdt = entity.getEndDateTime().toInstant().atZone(vnZone);

            boolean isStart00 = startZdt.getHour() == 0 && startZdt.getMinute() == 0;

            boolean isEnd2359 = endZdt.getHour() == 23 && endZdt.getMinute() == 59;

            boolean isFullDayRest = isStart00 && isEnd2359;

            if (isFullDayRest) {
                scheduleRepository.deleteById(requestDTO.getScheduleId());
                return null;
            } else {
                int updatedRows = scheduleRepository.updateAvailableStatusById(requestDTO.getScheduleId(), 2);
                if (updatedRows == 0) {
                    throw new BusinessException("Failed to update status");
                }
                entity = scheduleRepository.findById(requestDTO.getScheduleId()).orElseThrow();
            }
        }

        return mapToResponseDTO(entity);
    }

    @Override
    @Transactional
    public ScheduleResponseDTO updateScheduleWithOverlapCheck(UpdateScheduleRequestDTO request, String token) {
        Long scheduleId = request.getScheduleId();
        if (scheduleId == null) {
            throw new BusinessException("Schedule ID không được null! Vui lòng kiểm tra request.");
        }
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity userEntity = userRepository.getFirstByUsername(username);
        if (userEntity == null || userEntity.getBusinessProfile() == null) {
            throw new BusinessException(AuthMessage.USER_NOT_FOUND.getMessage());
        }
        Long requesterProfileId = userEntity.getId();
        ScheduleEntity existingSchedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new BusinessException(ScheduleMessage.NOT_FOUND.getMessage()));

        Long ownerProfileId = existingSchedule.getBusinessProfileEntity().getUserId();

        if (!Objects.equals(requesterProfileId, ownerProfileId)) {
            throw new BusinessException(ScheduleMessage.PERMISSION_ACCESS.getMessage());
        }

        Date newStart = request.getStartDateTime();
        Date newEnd = request.getEndDateTime();

        validateScheduleDates(newStart, newEnd, false);

        int newStatus = request.getAvailableStatus();

        ScheduleEntity entity = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy khung thời gian!"));

        Calendar cal = Calendar.getInstance();
        cal.setTime(newStart);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date dayDate = cal.getTime();

        List<ScheduleEntity> otherSlots = scheduleRepository.findOverlappingSlots(
                entity.getBusinessProfileEntity().getUserId(),
                dayDate,
                scheduleId
        );

        for (ScheduleEntity other : otherSlots) {
            if (newStart.before(other.getEndDateTime()) && newEnd.after(other.getStartDateTime())) {
                throw new RuntimeException("Thời gian mới bị trùng với slot khác (ID: " + other.getId() + "). Vui lòng chọn thời gian khác!");
            }
        }

        entity.setStartDateTime(newStart);
        entity.setEndDateTime(newEnd);
        entity.setAvailableStatus(newStatus);

        ScheduleEntity updatedEntity = scheduleRepository.save(entity);

        return mapToResponseDTO(updatedEntity);
    }

    @Override
    public String deleteSchedule(Long scheduleId) {
        ScheduleEntity scheduleEntity = scheduleRepository.findById(scheduleId).orElseThrow(
                () -> new BusinessException(ScheduleMessage.NOT_FOUND.getMessage())
        );
        int scheduleDeleted = scheduleRepository.deleteByScheduleId(scheduleEntity.getId());
        if (scheduleDeleted == 0) {
            throw new BusinessException(ScheduleMessage.DELETED_FAILED.getMessage());
        }
        return ScheduleMessage.DELETED_SUCCESS.getMessage();
    }

    private ScheduleResponseDTO mapToResponseDTO(ScheduleEntity entity) {
        return ScheduleResponseDTO.builder()
                .id(entity.getId())
                .startDateTime(entity.getStartDateTime())
                .endDateTime(entity.getEndDateTime())
                .availableStatus(entity.getAvailableStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private Date getStartOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0); // Quan trọng: Reset mili giây về 0
        return calendar.getTime();
    }

    private Date getEndOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }
}