package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.AvailableStatus;
import com.fotonhanh.entity.*;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.customrequest.*;
import com.fotonhanh.repository.*;
import com.fotonhanh.service.CustomRequestService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CustomRequestServiceImpl implements CustomRequestService {

    private final CustomRequestRepository customRequestRepository;
    private final CustomQuoteRepository customQuoteRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final ServicePackageRepository servicePackageRepository;
    private final TypeServicePackageRepository typeServicePackageRepository;
    private final ScheduleRepository scheduleRepository;

    @Override
    public CustomRequestResponseDto create(CreateCustomRequestDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity customer = userRepository.getFirstByUsername(username);
        if (customer == null) {
            throw new BusinessException("User not found");
        }

        BusinessProfileEntity photographer = businessProfileRepository.getFirstByUserId(payload.getId());
        if (photographer == null) {
            throw new BusinessException("Photographer not found");
        }

        CustomRequestEntity entity = CustomRequestEntity.builder()
                .customer(customer)
                .photographer(photographer)
                .purpose(payload.getPurpose())
                .expectedDate(payload.getExpectedDateTime())
                .expectedEndDate(payload.getExpectedEndDateTime())
                .location(payload.getLocation())
                .durationMinutes(payload.getDurationMinutes())
                .numberOfPhotos(payload.getNumberOfPhotos())
                .editingRequest(payload.getEditingRequest())
                .notes(payload.getNotes())
                .status("PENDING")
                .build();

        CustomRequestEntity saved = customRequestRepository.save(entity);
        return toDto(saved, true);
    }

    @Override
    public CustomRequestResponseDto getById(Long id) {
        CustomRequestEntity entity = customRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Custom request not found"));
        return toDto(entity, true);
    }

    @Override
    public Page<CustomRequestResponseDto> list(ListCustomRequestDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);

        if (user == null) {
            throw new RuntimeException("User not found for token");
        }


        Long photographerUserId = user.getId();


        int page = payload.getPage() != null ? payload.getPage() : 0;
        int size = payload.getSize() != null ? payload.getSize() : 10;
        Pageable pageable = PageRequest.of(page, size);

        String status = (payload.getStatus() != null && !payload.getStatus().isBlank())
                ? payload.getStatus()
                : null;


        Page<CustomRequestEntity> results = customRequestRepository.search(
                status,
                photographerUserId,
                payload.getMinDuration(),
                payload.getMaxDuration(),
                payload.getMinPhotos(),
                payload.getMaxPhotos(),
                payload.getFromDate(),
                payload.getToDate(),
                null,
                pageable
        );

        // ðŸ”¹ map DTO
        List<CustomRequestResponseDto> mapped = results.getContent().stream()
                .map(e -> toDto(e, false))
                .collect(Collectors.toList());

        return new PageImpl<>(mapped, pageable, results.getTotalElements());
    }

    @Override
    public Page<CustomRequestResponseDto> listOwner(ListCustomRequestDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);

        if (user == null) {
            throw new RuntimeException("User not found for token");
        }


        Long photographerUserId = user.getId();

        int page = payload.getPage() != null ? payload.getPage() : 0;
        int size = payload.getSize() != null ? payload.getSize() : 10;
        Pageable pageable = PageRequest.of(page, size);

        String status = (payload.getStatus() != null && !payload.getStatus().isBlank())
                ? payload.getStatus()
                : null;


        Page<CustomRequestEntity> results = customRequestRepository.searchByUser(
                status,
                photographerUserId,
                payload.getMinDuration(),
                payload.getMaxDuration(),
                payload.getMinPhotos(),
                payload.getMaxPhotos(),
                payload.getFromDate(),
                payload.getToDate(),
                null,
                pageable
        );

        List<CustomRequestResponseDto> mapped = results.getContent().stream()
                .map(e -> toDto(e, false))
                .collect(Collectors.toList());

        return new PageImpl<>(mapped, pageable, results.getTotalElements());
    }


    @Override
    public void sendQuote(Long requestId, QuoteRequestDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        if (user == null) throw new BusinessException("User not found");

        CustomRequestEntity request = customRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Custom request not found"));

        BusinessProfileEntity provider = businessProfileRepository.getFirstByUserId(user.getId());

        CustomQuoteEntity quote = CustomQuoteEntity.builder()
                .request(request)
                .provider(provider)
                .price(payload.getPrice())
                .deposit(payload.getDeposit())
                .numberOfPhotos(payload.getNumberOfPhotos())
                .durationMinutes(payload.getDurationMinutes())
                .turnaroundTime(payload.getTurnaroundTime())
                .note(payload.getNote())
                .build();

        customQuoteRepository.save(quote);

        // update request status to QUOTED
        request.setStatus("QUOTED");
        customRequestRepository.save(request);
    }

    @Override
    public void reject(Long requestId, RejectRequestDto payload, String token) {
        CustomRequestEntity request = customRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Custom request not found"));
        request.setStatus("REJECTED");
        request.setRejectReason(payload.getReason());
        customRequestRepository.save(request);
    }

    @Override
    public void approve(Long requestId, ApproveRequestDto payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        if (user == null) throw new BusinessException("User not found");

        CustomRequestEntity request = customRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Custom request not found"));

        // Only requester (customer) can approve
        if (request.getCustomer() != null) {
            if (request.getCustomer().getId() == null || !request.getCustomer().getId().equals(user.getId())) {
                throw new BusinessException("Permission denied");
            }
        } else if (request.getCreatedBy() != null && !request.getCreatedBy().equals(username)) {
            throw new BusinessException("Permission denied");
        }

        if (payload == null || payload.getQuoteId() == null) {
            throw new BusinessException("QuoteId is required");
        }

        CustomQuoteEntity quote = customQuoteRepository.findById(payload.getQuoteId())
                .orElseThrow(() -> new BusinessException("Quote not found"));

        if (quote.getRequest() == null || !quote.getRequest().getId().equals(requestId)) {
            throw new BusinessException("Quote does not belong to this request");
        }

        // Update request status to ACCEPTED
        request.setStatus("ACCEPTED");
        request.setRejectReason(null);
        CustomRequestEntity savedCustomRequest = customRequestRepository.save(request);

        // Create service package for provider
        BusinessProfileEntity provider = quote.getProvider();
        if (provider == null || provider.getUserId() == null) {
            throw new BusinessException("Provider not found for quote");
        }

        TypeServicePackageEntity type;
        if (payload.getTypeId() != null) {
            type = typeServicePackageRepository.findById(payload.getTypeId())
                    .orElseThrow(() -> new BusinessException("Service type not found"));
            if (type.getBusinessProfile() == null || !provider.getUserId().equals(type.getBusinessProfile().getUserId())) {
                throw new BusinessException("Service type does not belong to provider");
            }
        } else {
            List<TypeServicePackageEntity> types =
                    typeServicePackageRepository.findByBusinessProfile_UserId(provider.getUserId());
            if (types == null || types.isEmpty()) {
                throw new BusinessException("Provider has no service types configured");
            }
            type = types.get(0);
        }

        ServicePackageEntity.TurnaroundTime ta;
        String taText = quote.getTurnaroundTime() + "";
        try {
            ta = (taText != null) ? ServicePackageEntity.TurnaroundTime.valueOf(taText) : ServicePackageEntity.TurnaroundTime.CUSTOM;
        } catch (Exception ex) {
            ta = ServicePackageEntity.TurnaroundTime.CUSTOM;
        }

        ServicePackageEntity sp = new ServicePackageEntity();
        sp.setTypeServicePackage(type);
        sp.setName((request.getPurpose() != null)
                ? request.getPurpose()
                : ("Custom Service #" + request.getId()));
        String desc = "Custom service generated from request #" + request.getId();
        if (request.getPurpose() != null) desc += ". Purpose: " + request.getPurpose();
        if (request.getLocation() != null) desc += ". Location: " + request.getLocation();
        if (quote.getNote() != null) desc += ". Note: " + quote.getNote();
        sp.setDescription(desc);
        Long price = quote.getPrice() != null ? Math.round(quote.getPrice()) : 0L;
        Long deposit = quote.getDeposit() != null ? Math.round(quote.getDeposit()) : 0L;
        sp.setPrice(price);
        sp.setDeposit(deposit);
        sp.setDurationMinutes(quote.getDurationMinutes() != null ? quote.getDurationMinutes() : request.getDurationMinutes());
        sp.setNumberOfPhotos(quote.getNumberOfPhotos() != null ? quote.getNumberOfPhotos() : request.getNumberOfPhotos());
        sp.setTurnaroundTime(ta);
        if (ta == ServicePackageEntity.TurnaroundTime.CUSTOM && taText != null) {
            sp.setCustomTurnaroundTimeText(taText);
        }
        sp.setScopeOfWork(request.getEditingRequest());
        sp.setMaxParticipants(null);
        sp.setActive(true);

        ServicePackageEntity savedServicePackage = servicePackageRepository.save(sp);

        saveSchedulesWithCustomService(savedServicePackage, savedCustomRequest);
    }

    private void saveSchedulesWithCustomService(ServicePackageEntity servicePackage, CustomRequestEntity customRequest) {
        if (servicePackage == null) {
            throw new BusinessException("Lỗi khi lưu dịch vụ!");
        }
        if (customRequest == null) {
            throw new BusinessException("Lỗi khi lưu yêu cầu tạo dịch vụ tùy chỉnh!");
        }
        BusinessProfileEntity providerProfile = servicePackage.getTypeServicePackage().getBusinessProfile();
        Long servicePackageId = servicePackage.getPackageId();
        Date startDateTime = customRequest.getExpectedDate();
        Date endDateTime = customRequest.getExpectedDate();

        ScheduleEntity scheduleEntity = new ScheduleEntity();
        scheduleEntity.setServicePackageId(servicePackageId);
        scheduleEntity.setBusinessProfileEntity(providerProfile);
        scheduleEntity.setStartDateTime(startDateTime);
        scheduleEntity.setEndDateTime(endDateTime);
        scheduleEntity.setAvailableStatus(AvailableStatus.REST.getValue());

        scheduleRepository.save(scheduleEntity);
    }

    private CustomRequestResponseDto toDto(CustomRequestEntity e, boolean includeQuotes) {
        List<QuoteResponseDto> quoteDtos = null;
        if (includeQuotes && e.getQuotes() != null) {
            quoteDtos = e.getQuotes().stream().map(q -> QuoteResponseDto.builder()
                    .id(q.getId())
                    .price(q.getPrice())
                    .deposit(q.getDeposit())
                    .numberOfPhotos(q.getNumberOfPhotos())
                    .durationMinutes(q.getDurationMinutes())
                    .turnaroundTime(q.getTurnaroundTime())
                    .note(q.getNote())
                    .createdAt(q.getCreatedAt())
                    .createdBy(q.getCreatedBy())
                    .build()).collect(Collectors.toList());
        }

        return CustomRequestResponseDto.builder()
                .id(e.getId())
                .photographerId(e.getPhotographer() != null ? e.getPhotographer().getUserId() : null)
                .photographerName(e.getPhotographer() != null ? e.getPhotographer().getName() : null)
                .customerUsername(e.getCustomer() != null ? e.getCustomer().getUsername() : e.getCreatedBy())
                .purpose(e.getPurpose())
                .expectedDate(e.getExpectedDate())
                .expectedEndDate(e.getExpectedEndDate())
                .location(e.getLocation())
                .durationMinutes(e.getDurationMinutes())
                .numberOfPhotos(e.getNumberOfPhotos())
                .editingRequest(e.getEditingRequest())
                .notes(e.getNotes())
                .status(e.getStatus())
                .rejectReason(e.getRejectReason())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .quotes(quoteDtos)
                .build();
    }
}
