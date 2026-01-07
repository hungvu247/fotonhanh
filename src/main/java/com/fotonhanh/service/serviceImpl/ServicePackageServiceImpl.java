package com.fotonhanh.service.serviceImpl;
import com.fotonhanh.constant.ApprovalStatus;
import com.fotonhanh.entity.*;
import com.fotonhanh.mapper.ServicePackageMapper;
import com.fotonhanh.model.BusinessLocationDTO;
import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.notification.CreateNotificationDto;
import com.fotonhanh.model.request.ApprovalRequest;
import com.fotonhanh.model.request.ModifyPackageExtrasRequest;
import com.fotonhanh.model.review.RatingRow;
import com.fotonhanh.model.servicePackage.SearchServicePackageDto;
import com.fotonhanh.model.servicePackage.ServicePackageDto;
import com.fotonhanh.model.servicePackage.ServicePackageImageDto;
import com.fotonhanh.repository.*;
import com.fotonhanh.service.EmailService;
import com.fotonhanh.service.NotificationService;
import com.fotonhanh.service.ServicePackageService;
import com.fotonhanh.util.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ServicePackageServiceImpl implements ServicePackageService {

    private final ServicePackageRepository repository;
    private final ServicePackageMapper mapper;
    private final TypeServicePackageRepository typeServicePackageRepository;
    private final CategoryRepository categoryRepository;
    private final ExtraServiceRepository extraServiceRepository;
    private final ServicePackageImageRepository imageRepository;
    private final BusinessLocationRepository businessLocationRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;


    private UserEntity getUserFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null) throw new RuntimeException("Token không hợp lệ hoặc hết hạn");

        return userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> new RuntimeException("User không tồn tại: " + username));
    }

    private void assertOwnerOfPackage(ServicePackageEntity pkg, Long userId) {
        Long ownerId = pkg.getTypeServicePackage().getBusinessProfile().getUserId();
        if (!Objects.equals(ownerId, userId)) {
            throw new AccessDeniedException("Bạn không có quyền thao tác gói dịch vụ này.");
        }
    }


    @Override
    @Transactional
    public ServicePackageDto create(@Valid ServicePackageDto payload, String token) {

        UserEntity user = getUserFromToken(token);
        Long userId = user.getId();

        if (repository.existsByNameAndUserId(payload.getName(), userId)) {
            throw new RuntimeException("Tên gói dịch vụ '" + payload.getName() + "' đã tồn tại trong danh sách của bạn.");
        }

        TypeServicePackageEntity type = typeServicePackageRepository.findById(payload.getTypeId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy loại dịch vụ với ID: " + payload.getTypeId()));

        if (!Objects.equals(type.getBusinessProfile().getUserId(), userId)) {
            throw new AccessDeniedException("Bạn không có quyền tạo gói dịch vụ cho loại dịch vụ này.");
        }

        if (payload.getCategoryId() == null) {
            throw new IllegalArgumentException("Danh mục là bắt buộc, vui lòng chọn danh mục.");
        }

        CategoryEntity category = categoryRepository.findById(payload.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + payload.getCategoryId()));

        ServicePackageEntity entity = mapper.toEntity(payload);
        entity.setTypeServicePackage(type);
        entity.setCategory(category);
        entity.setApprovalStatus(ApprovalStatus.PENDING);
        entity.setActive(false);
        entity.setLastRequestAt(new Date());
        ServicePackageEntity saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public ServicePackageDto update(Long id, @Valid ServicePackageDto payload, String token) {

        UserEntity user = getUserFromToken(token);

        ServicePackageEntity existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy gói dịch vụ với ID: " + id));

        assertOwnerOfPackage(existing, user.getId());

        // Lưu lại trạng thái cũ
        ApprovalStatus oldStatus = existing.getApprovalStatus();

        // ====== VALIDATE & CẬP NHẬT ======
        if (payload.getName() != null && !payload.getName().equals(existing.getName())) {
            boolean isDuplicate = repository.existsByNameAndUserIdAndPackageIdNot(
                    payload.getName(),
                    existing.getTypeServicePackage().getBusinessProfile().getUserId(),
                    id
            );
            if (isDuplicate) {
                throw new RuntimeException(
                        "Tên gói dịch vụ '" + payload.getName() + "' đã được sử dụng ở gói khác."
                );
            }
        }

        existing.setName(payload.getName());
        existing.setDescription(payload.getDescription());
        existing.setPrice(payload.getPrice());
        existing.setDeposit(payload.getDeposit());
        existing.setDurationMinutes(payload.getDurationMinutes());
        existing.setNumberOfPhotos(payload.getNumberOfPhotos());
        existing.setScopeOfWork(payload.getScopeOfWork());
        existing.setMaxParticipants(payload.getMaxParticipants());
        existing.setCustomTurnaroundTimeText(payload.getCustomTurnaroundTimeText());
        existing.setActive(payload.getActive());

        if (payload.getTurnaroundTime() != null) {
            existing.setTurnaroundTime(ServicePackageEntity.TurnaroundTime.valueOf(payload.getTurnaroundTime()));
        } else {
            existing.setTurnaroundTime(null);
        }

        if (payload.getTypeId() != null) {
            TypeServicePackageEntity newType = typeServicePackageRepository.findById(payload.getTypeId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy loại dịch vụ với ID: " + payload.getTypeId()));

            if (!Objects.equals(newType.getBusinessProfile().getUserId(), user.getId())) {
                throw new AccessDeniedException("Bạn không có quyền gán type này.");
            }
            existing.setTypeServicePackage(newType);
        }

        if (payload.getCategoryId() != null) {
            CategoryEntity category = categoryRepository.findById(payload.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + payload.getCategoryId()));
            existing.setCategory(category);
        }


        if (ApprovalStatus.REJECTED.equals(oldStatus)) {

            existing.setApprovalStatus(ApprovalStatus.PENDING);
            existing.setActive(false);
            existing.setApprovedAt(null);
            existing.setApprovedBy(null);
            existing.setLastRequestAt(new Date());
            notifyAdminsNewServicePending(existing);
        }

        ServicePackageEntity saved = repository.save(existing);
        return mapper.toDto(saved);
    }


    @Override
    @Transactional
    public void deleteById(Long id, String token) {
        UserEntity user = getUserFromToken(token);

        ServicePackageEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy gói dịch vụ với ID: " + id));

        assertOwnerOfPackage(entity, user.getId());
        if (repository.hasBookings(id)) {
            throw new RuntimeException("Không thể xóa gói dịch vụ này vì đã có khách hàng đặt lịch. Bạn có thể tắt trạng thái 'active' thay vì xóa.");
        }
        repository.delete(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ServicePackageDto getById(Long id) {

        ServicePackageEntity entity = repository.findByIdWithExtraServices(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy gói dịch vụ id=" + id));


        if (Boolean.FALSE.equals(entity.getActive())) {
            throw new RuntimeException("Không tìm thấy gói dịch vụ id=" + id);
        }

        ServicePackageDto dto = mapper.toDto(entity);


        List<ServicePackageImageEntity> images = imageRepository.findByServicePackage_PackageId(id);
        dto.setImages(images.stream().map(this::convertImageToDto).collect(Collectors.toList()));


        Long ownerUserId = entity.getTypeServicePackage().getBusinessProfile().getUserId();
        List<BusinessLocationEntity> locations =
                businessLocationRepository.findByUser_IdOrderByPrimaryAddressDescUpdatedAtDesc(ownerUserId);
        dto.setLocations(locations.stream().map(loc -> toBusinessLocationDto(loc, ownerUserId)).toList());

        return dto;
    }


    private Map<Long, Integer> calculateGlobalHotRank(boolean activeOnly) {
        Pageable topPageable = PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "bookingCount"));
        Page<RatingRow> topPackages = repository.searchAgg(
                null, null, null, null, null, null, null,
                null,
                null, null,
                null, null,
                null, null,
                null,
                activeOnly,
                topPageable
        );

        Map<Long, Integer> hotRankMap = new HashMap<>();
        List<RatingRow> topList = topPackages.getContent();

        for (int i = 0; i < topList.size(); i++) {
            RatingRow row = topList.get(i);
            if (row.getBookingCount() != null && row.getBookingCount() > 0) {
                hotRankMap.put(row.getPackageId(), i + 1);
            }
        }
        return hotRankMap;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ServicePackageDto> getAll(
            SearchServicePackageDto payload,
            int page,
            int size,
            boolean activeOnly
    ) {
        Map<Long, Integer> globalHotRankMap = calculateGlobalHotRank(activeOnly);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "avgRating"));

        Page<RatingRow> aggPage = repository.searchAgg(
                payload.getKeyword(),
                payload.getMinPrice(),
                payload.getMaxPrice(),
                payload.getMinDurationMinutes(),
                payload.getMaxDurationMinutes(),
                payload.getMinPhotos(),
                payload.getMaxPhotos(),
                payload.getBusinessProfileId(),
                payload.getMinAvgRating(),
                payload.getMinReviewCount(),
                payload.getTypeId(),
                payload.getCategoryId(),
                payload.getProvince(),
                payload.getDistrict(),
                payload.getApprovalStatus(),
                activeOnly,
                pageable
        );

        if (aggPage.isEmpty()) {
            return PageResponse.of(Page.empty(pageable));
        }

        List<Long> packageIds = aggPage.getContent().stream().map(RatingRow::getPackageId).toList();

        List<ServicePackageEntity> entities = repository.findByPackageIdInWithExtraServices(packageIds);
        Map<Long, ServicePackageEntity> entityById = entities.stream()
                .collect(Collectors.toMap(ServicePackageEntity::getPackageId, e -> e));

        // images map
        List<ServicePackageImageEntity> allImages = imageRepository.findByServicePackage_PackageIdIn(packageIds);
        Map<Long, List<ServicePackageImageDto>> imagesByPackageId =
                allImages.stream().collect(Collectors.groupingBy(
                        img -> img.getServicePackage().getPackageId(),
                        Collectors.mapping(this::convertImageToDto, Collectors.toList())
                ));

        // locations map by owner userId
        List<Long> ownerUserIds = entities.stream()
                .map(e -> e.getTypeServicePackage().getBusinessProfile().getUserId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<BusinessLocationEntity> allLocations =
                businessLocationRepository.findByUser_IdInOrderByPrimaryAddressDescUpdatedAtDesc(ownerUserIds);

        Map<Long, List<BusinessLocationEntity>> locationsByUserId =
                allLocations.stream().collect(Collectors.groupingBy(loc -> loc.getUser().getId()));

        // build dto list theo thứ tự aggPage
        List<ServicePackageDto> dtoList = new ArrayList<>(packageIds.size());

        for (RatingRow row : aggPage.getContent()) {
            ServicePackageEntity entity = entityById.get(row.getPackageId());
            if (entity == null) continue;

            ServicePackageDto dto = mapper.toDto(entity);
            dto.setAvgRating(row.getAvgRating());
            dto.setReviewCount(row.getReviewCount());
            dto.setBookingCount(row.getBookingCount());
            dto.setHotRank(globalHotRankMap.get(row.getPackageId()));

            dto.setImages(imagesByPackageId.getOrDefault(entity.getPackageId(), new ArrayList<>()));

            Long ownerUserId = entity.getTypeServicePackage().getBusinessProfile().getUserId();
            List<BusinessLocationEntity> locs = locationsByUserId.getOrDefault(ownerUserId, Collections.emptyList());

            dto.setLocations(locs.stream().map(loc -> toBusinessLocationDto(loc, ownerUserId)).toList());

            dtoList.add(dto);
        }

        Page<ServicePackageDto> dtoPage = new PageImpl<>(dtoList, pageable, aggPage.getTotalElements());
        return PageResponse.of(dtoPage);
    }

//    @Override
//    @Transactional(readOnly = true)
//    public List<ServicePackageDto> getAllByBusinessProfileId(Long businessProfileId) {
//        List<ServicePackageEntity> basicEntities = repository.findByTypeServicePackage_BusinessProfile_UserId(businessProfileId);
//        if (basicEntities.isEmpty()) return new ArrayList<>();
//
//        List<Long> packageIds = basicEntities.stream().map(ServicePackageEntity::getPackageId).toList();
//
//        List<ServicePackageEntity> entitiesWithExtras = repository.findByPackageIdInWithExtraServices(packageIds);
//
//        List<ServicePackageImageEntity> allImages = imageRepository.findByServicePackage_PackageIdIn(packageIds);
//        Map<Long, List<ServicePackageImageDto>> imagesByPackageId =
//                allImages.stream().collect(Collectors.groupingBy(
//                        img -> img.getServicePackage().getPackageId(),
//                        Collectors.mapping(this::convertImageToDto, Collectors.toList())
//                ));
//
//        return entitiesWithExtras.stream().map(entity -> {
//            ServicePackageDto dto = mapper.toDto(entity);
//            dto.setImages(imagesByPackageId.getOrDefault(entity.getPackageId(), new ArrayList<>()));
//            return dto;
//        }).collect(Collectors.toList());
//    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicePackageDto> getAllByBusinessProfileId(Long businessProfileId) {
        Long studioId = businessProfileId;

        List<ServicePackageEntity> basicEntities = repository.findByTypeServicePackage_BusinessProfile_UserId(businessProfileId);
        if (basicEntities.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> packageIds = basicEntities.stream()
                .map(ServicePackageEntity::getPackageId)
                .toList();

        List<ServicePackageEntity> entitiesWithExtras = repository.findByPackageIdInWithExtraServices(packageIds);

        List<ServicePackageImageEntity> allImages = imageRepository.findByServicePackage_PackageIdIn(packageIds);
        Map<Long, List<ServicePackageImageDto>> imagesByPackageId = allImages.stream()
                .collect(Collectors.groupingBy(
                        img -> img.getServicePackage().getPackageId(),
                        Collectors.mapping(this::convertImageToDto, Collectors.toList())
                ));

        List<Object[]> ratingStats = repository.findRatingStatsByPackageIds(packageIds);

        Map<Long, Double> avgRatingMap = new HashMap<>();
        Map<Long, Long> reviewCountMap = new HashMap<>();

        for (Object[] row : ratingStats) {
            Long pkgId = (Long) row[0];
            Double avg = (Double) row[1];
            Long count = (Long) row[2];
            avgRatingMap.put(pkgId, avg);
            reviewCountMap.put(pkgId, count);
        }

        List<Object[]> bookingStats = repository.findBookingCountByPackageIds(packageIds, studioId);

        Map<Long, Long> bookingCountMap = bookingStats.stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));
        return entitiesWithExtras.stream().map(entity -> {
            ServicePackageDto dto = mapper.toDto(entity);

            // Set images
            dto.setImages(imagesByPackageId.getOrDefault(entity.getPackageId(), new ArrayList<>()));

            // Set stats
            dto.setAvgRating(avgRatingMap.getOrDefault(entity.getPackageId(), 0.0));
            dto.setReviewCount(reviewCountMap.getOrDefault(entity.getPackageId(), 0L));
            dto.setBookingCount(bookingCountMap.getOrDefault(entity.getPackageId(), 0L));

            return dto;
        }).collect(Collectors.toList());
    }



    @Override
    @Transactional
    public ServicePackageDto addMultipleExtraServicesToPackage(Long packageId, ModifyPackageExtrasRequest request, String token) {
        UserEntity user = getUserFromToken(token);

        ServicePackageEntity servicePackage = repository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy gói dịch vụ với ID: " + packageId));

        assertOwnerOfPackage(servicePackage, user.getId());

        List<ExtraServiceEntity> servicesToAdd = extraServiceRepository.findAllById(request.getExtraServiceIds());
        servicePackage.getIncludedExtraServices().addAll(servicesToAdd);

        return mapper.toDto(repository.save(servicePackage));
    }

    @Override
    @Transactional
    public ServicePackageDto removeMultipleExtraServicesFromPackage(Long packageId, ModifyPackageExtrasRequest request, String token) {
        UserEntity user = getUserFromToken(token);

        ServicePackageEntity servicePackage = repository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy gói dịch vụ với ID: " + packageId));

        assertOwnerOfPackage(servicePackage, user.getId());

        List<ExtraServiceEntity> servicesToRemove = extraServiceRepository.findAllById(request.getExtraServiceIds());
        servicePackage.getIncludedExtraServices().removeAll(servicesToRemove);

        return mapper.toDto(repository.save(servicePackage));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ServicePackageDto> getAllForOwner(
            SearchServicePackageDto payload,
            int page,
            int size,
            String token
    ) {
        UserEntity user = getUserFromToken(token);


        payload.setBusinessProfileId(user.getId());
        payload.setApprovalStatus(null);

        return getAll(payload, page, size, false);
    }


    @Override
    @Transactional
    public ServicePackageDto updateExtraServicesForPackage(Long packageId, ModifyPackageExtrasRequest request, String token) {
        UserEntity user = getUserFromToken(token);

        ServicePackageEntity servicePackage = repository.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy gói dịch vụ với ID: " + packageId));

        assertOwnerOfPackage(servicePackage, user.getId());

        Set<ExtraServiceEntity> newExtraServices = new HashSet<>(extraServiceRepository.findAllById(request.getExtraServiceIds()));
        servicePackage.getIncludedExtraServices().clear();
        servicePackage.getIncludedExtraServices().addAll(newExtraServices);

        return mapper.toDto(repository.save(servicePackage));
    }


    private ServicePackageImageDto convertImageToDto(ServicePackageImageEntity entity) {
        if (entity == null) return null;
        return ServicePackageImageDto.builder()
                .imageId(entity.getImageId())
                .imageUrl(entity.getImageUrl())
                .caption(entity.getCaption())
                .isPrimary(entity.getIsPrimary())
                .build();
    }

    private BusinessLocationDTO toBusinessLocationDto(BusinessLocationEntity e, Long ownerUserId) {
        BusinessLocationDTO dto = new BusinessLocationDTO();
        dto.setPhone(e.getPhone());
        dto.setProvince(e.getProvince());
        dto.setDistrict(e.getDistrict());
        dto.setWard(e.getWard());
        dto.setAddressLine(e.getAddressLine());
        dto.setPrimaryAddress(Boolean.TRUE.equals(e.getPrimaryAddress()));

        Long locUserId = e.getUser() != null ? e.getUser().getId() : null;
        dto.setUserId(locUserId);
        dto.setBusinessProfileId(null);
        dto.setIsUser(Objects.equals(locUserId, ownerUserId));
        return dto;
    }

    @Override
    @Transactional
    public ServicePackageDto approvePackage(Long packageId, ApprovalRequest request, String token) {
        UserEntity admin = getUserFromToken(token);

        if (!isAdmin(admin)) {
            throw new AccessDeniedException("Bạn không có quyền thực hiện thao tác này.");
        }

        ServicePackageEntity entity = repository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy gói dịch vụ với ID: " + packageId));

        ApprovalStatus newStatus;
        try {
            newStatus = ApprovalStatus.valueOf(request.getApprovalStatus());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Trạng thái không hợp lệ: " + request.getApprovalStatus());
        }

        if (newStatus == ApprovalStatus.REJECTED) {

            if (request.getRejectionReason() == null || request.getRejectionReason().isBlank()) {
                throw new RuntimeException("Vui lòng nhập lý do từ chối.");
            }
            entity.setRejectionReason(request.getRejectionReason());
            entity.setActive(false);

            notifyServiceRejected(entity, admin, request.getRejectionReason());

        } else if (newStatus == ApprovalStatus.APPROVED) {

            entity.setApprovedAt(new Date());
            entity.setApprovedBy(admin.getUsername());
            entity.setRejectionReason(null);
            entity.setActive(true);

            notifyServiceApproved(entity, admin);
        }

        entity.setApprovalStatus(newStatus);
        ServicePackageEntity saved = repository.save(entity);

        return mapper.toDto(saved);
    }


    @Override
    @Transactional(readOnly = true)
    public PageResponse<ServicePackageDto> getPendingPackages(int page, int size, String token) {
        UserEntity admin = getUserFromToken(token);

        if (!isAdmin(admin)) {
            throw new AccessDeniedException("Bạn không có quyền xem danh sách này.");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<ServicePackageEntity> entities = repository.findPendingPackages(pageable);

        List<ServicePackageDto> dtoList = entities.getContent().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());

        Page<ServicePackageDto> dtoPage = new PageImpl<>(dtoList, pageable, entities.getTotalElements());
        return PageResponse.of(dtoPage);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countPendingPackages(String token) {
        UserEntity admin = getUserFromToken(token);

        if (!isAdmin(admin)) {
            throw new AccessDeniedException("Bạn không có quyền xem thông tin này.");
        }

        return repository.countPendingPackages();
    }



    private boolean isAdmin(UserEntity user) {
        return user.getRoles().stream()
                .anyMatch(role -> "ROLE_ADMIN".equalsIgnoreCase(role.getName()));
    }

    @Async
    private void notifyAdminsNewServicePending(ServicePackageEntity servicePackage) {
        try {
            List<UserEntity> admins = userRepository.findByRolesName("ROLE_ADMIN");

            if (admins.isEmpty()) {

                return;
            }

            for (UserEntity admin : admins) {
                CreateNotificationDto notificationDto = CreateNotificationDto.builder()
                        .userId(admin.getId())
                        .title("🔔 Gói dịch vụ mới cần duyệt")
                        .message("Gói dịch vụ '" + servicePackage.getName() + "' đang chờ phê duyệt.")
                        .type(NotificationEntity.NotificationType.SERVICE_PENDING_REVIEW)
                        .referenceId(servicePackage.getPackageId())
                        .targetUrl("/admin/service-packages/pending")
                        .build();

                notificationService.createNotification(notificationDto);

                if (admin.getEmail() != null) {
                    emailService.sendEmailNewServicePendingToAdmin(
                            admin.getEmail(),
                            admin.getFullName(),
                            servicePackage.getPackageId(),
                            servicePackage.getName()
                    );
                }
            }
        } catch (Exception e) {

        }
    }

    @Async
    private void notifyServiceApproved(ServicePackageEntity servicePackage, UserEntity admin) {
        try {
            Long ownerId = servicePackage.getTypeServicePackage().getBusinessProfile().getUserId();
            UserEntity owner = userRepository.findById(ownerId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy chủ sở hữu"));

            CreateNotificationDto notificationDto = CreateNotificationDto.builder()
                    .userId(owner.getId())
                    .title("✅ Gói dịch vụ đã được duyệt")
                    .message("Gói dịch vụ '" + servicePackage.getName() + "' đã được phê duyệt và hiển thị công khai.")
                    .type(NotificationEntity.NotificationType.SERVICE_APPROVED)
                    .referenceId(servicePackage.getPackageId())
                    .targetUrl("/owner/services")
                    .build();

            notificationService.createNotification(notificationDto);

            if (owner.getEmail() != null) {
                emailService.sendEmailServiceApproved(
                        owner.getEmail(),
                        owner.getFullName(),
                        servicePackage.getPackageId(),
                        servicePackage.getName(),
                        admin.getFullName()
                );
            }

        } catch (Exception e) {

        }
    }

    @Async
    private void notifyServiceRejected(ServicePackageEntity servicePackage, UserEntity admin, String reason) {
        try {
            Long ownerId = servicePackage.getTypeServicePackage().getBusinessProfile().getUserId();
            UserEntity owner = userRepository.findById(ownerId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy chủ sở hữu"));

            CreateNotificationDto notificationDto = CreateNotificationDto.builder()
                    .userId(owner.getId())
                    .title("Gói dịch vụ bị từ chối")
                    .message("Gói dịch vụ '" + servicePackage.getName() + "' đã bị từ chối. Lý do: " + reason)
                    .type(NotificationEntity.NotificationType.SERVICE_REJECTED)
                    .referenceId(servicePackage.getPackageId())
                    .targetUrl("/owner/services")
                    .build();

            notificationService.createNotification(notificationDto);

            if (owner.getEmail() != null) {
                emailService.sendEmailServiceRejected(
                        owner.getEmail(),
                        owner.getFullName(),
                        servicePackage.getPackageId(),
                        servicePackage.getName(),
                        reason,
                        admin.getFullName()
                );
            }

        } catch (Exception e) {

        }
    }
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ServicePackageDto> getAllForAdmin(
            SearchServicePackageDto payload,
            int page,
            int size,
            String token
    ) {
        UserEntity admin = getUserFromToken(token);

        if (!isAdmin(admin)) {
            throw new AccessDeniedException("Bạn không có quyền xem danh sách này.");
        }


        return getAll(payload, page, size, false);
    }

}
