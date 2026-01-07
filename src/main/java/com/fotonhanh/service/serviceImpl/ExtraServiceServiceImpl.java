package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.ExtraServiceEntity;
import com.fotonhanh.entity.ExtraServiceImageEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.ExtraServiceDTO;
import com.fotonhanh.model.ExtraServiceImageDto; // Import DTO mới
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.ExtraServiceImageRepository; // Import Repository ảnh
import com.fotonhanh.repository.ExtraServiceRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.ExtraServiceImageService;
import com.fotonhanh.service.ExtraServiceService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ExtraServiceServiceImpl implements ExtraServiceService {

    private final ExtraServiceRepository extraServiceRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final UserRepository userRepository;
    private final ExtraServiceImageService extraServiceImageService;
    private final ExtraServiceImageRepository extraServiceImageRepository;


    private ExtraServiceDTO convertToDTO(ExtraServiceEntity entity) {
        ExtraServiceDTO dto = new ExtraServiceDTO();
        dto.setExtraServiceId(entity.getExtraServiceId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setPrice(entity.getPrice());
        dto.setActive(entity.getActive());
        return dto;
    }

    private ExtraServiceImageDto convertImageToDto(ExtraServiceImageEntity entity) {
        return ExtraServiceImageDto.builder()
                .imageId(entity.getImageId())
                .imageUrl(entity.getImageUrl())
                .caption(entity.getCaption())
                .isPrimary(entity.getIsPrimary())
                .build();
    }


    private BusinessProfileEntity getCurrentBusinessProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalStateException("User is not authenticated.");
        }
        String principalName = auth.getName();

        UserEntity currentUser = userRepository.findByUsername(principalName)
                .or(() -> userRepository.findByEmail(principalName))
                .orElseThrow(() -> new RuntimeException("User không tồn tại: " + principalName));

        Long userId = currentUser.getId();
        return businessProfileRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Business Profile cho user: " + principalName));
    }

    private void checkOwnership(ExtraServiceEntity extraService, BusinessProfileEntity business) {
        if (!extraService.getBusinessProfile().getUserId().equals(business.getUserId())) {
            throw new AccessDeniedException("Bạn không có quyền truy cập tài nguyên này.");
        }
    }


    private ExtraServiceEntity findEntityById(Long id) {
        BusinessProfileEntity business = getCurrentBusinessProfile();
        ExtraServiceEntity extraService = extraServiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy Dịch Vụ Đi Kèm với ID: " + id));
        checkOwnership(extraService, business);
        return extraService;
    }

    @Override
    public ExtraServiceEntity createExtraService(ExtraServiceDTO dto) {
        BusinessProfileEntity business = getCurrentBusinessProfile();
        ExtraServiceEntity extraService = new ExtraServiceEntity();

        extraService.setName(dto.getName());
        extraService.setDescription(dto.getDescription());
        extraService.setPrice(dto.getPrice());
        extraService.setActive(dto.getActive());
        extraService.setBusinessProfile(business);

        return extraServiceRepository.save(extraService);
    }


    @Override
    public ExtraServiceDTO getExtraServiceById(Long id) {
        ExtraServiceEntity entity = findEntityById(id);


        ExtraServiceDTO dto = convertToDTO(entity);


        List<ExtraServiceImageEntity> images = extraServiceImageRepository.findByExtraService_ExtraServiceId(id);


        dto.setImages(images.stream()
                .map(this::convertImageToDto)
                .collect(Collectors.toList()));

        return dto;
    }


    @Override
    public List<ExtraServiceDTO> getAllExtraServicesForCurrentUser() {
        BusinessProfileEntity business = getCurrentBusinessProfile();
        List<ExtraServiceEntity> entities = extraServiceRepository.findByBusinessProfile_UserId(business.getUserId());

        if (entities.isEmpty()) {
            return new ArrayList<>();
        }


        List<Long> extraServiceIds = entities.stream()
                .map(ExtraServiceEntity::getExtraServiceId)
                .collect(Collectors.toList());


        List<ExtraServiceImageEntity> allImages = extraServiceImageRepository.findByExtraService_ExtraServiceIdIn(extraServiceIds);


        Map<Long, List<ExtraServiceImageDto>> imagesMap = allImages.stream()
                .collect(Collectors.groupingBy(
                        img -> img.getExtraService().getExtraServiceId(),
                        Collectors.mapping(this::convertImageToDto, Collectors.toList())
                ));


        return entities.stream()
                .map(entity -> {
                    ExtraServiceDTO dto = convertToDTO(entity);
                    dto.setImages(imagesMap.getOrDefault(entity.getExtraServiceId(), new ArrayList<>()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public ExtraServiceEntity updateExtraService(Long id, ExtraServiceDTO dto) {
        ExtraServiceEntity existingService = findEntityById(id);

        existingService.setName(dto.getName());
        existingService.setDescription(dto.getDescription());
        existingService.setPrice(dto.getPrice());
        existingService.setActive(dto.getActive());

        return extraServiceRepository.save(existingService);
    }

    @Override
    public void deleteExtraService(Long id) {
        ExtraServiceEntity extraService = findEntityById(id);
        if (extraServiceRepository.isUsedInActiveServicePackages(id)) {
            List<String> packageNames = extraServiceRepository
                    .findActiveServicePackageNamesUsingExtraService(id);

            throw new RuntimeException(
                    "Không thể xóa dịch vụ bổ sung '" + extraService.getName() +
                            "' vì đang được sử dụng trong " + packageNames.size() +
                            " gói dịch vụ đang hoạt động: " + String.join(", ", packageNames) + ". " +
                            "Vui lòng gỡ dịch vụ này khỏi các gói hoặc tắt trạng thái 'active' thay vì xóa."
            );
        }

        List<ExtraServiceImageEntity> imagesToDelete = new ArrayList<>(extraService.getImages());

        for (ExtraServiceImageEntity image : imagesToDelete) {
            try {
                extraServiceImageService.deleteImage(image.getImageId());
            } catch (IOException e) {
                System.err.println("Lỗi khi xóa ảnh " + image.getImageId() + " từ Cloudinary: " + e.getMessage());
            }
        }
        extraServiceRepository.delete(extraService);
    }
}