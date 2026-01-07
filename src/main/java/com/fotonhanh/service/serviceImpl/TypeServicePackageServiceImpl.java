package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.AuthMessage;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.TypeServicePackageEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.mapper.TypeServicePackageMapper;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.typeServicePackage.TypeServicePackageDto;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.TypeServicePackageRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.TypeServicePackageService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeServicePackageServiceImpl implements TypeServicePackageService {

    private final TypeServicePackageRepository typeRepo;
    private final BusinessProfileRepository businessRepo;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final TypeServicePackageMapper mapper;


    private UserEntity getUserFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        if (user == null) {
            throw new BusinessException(AuthMessage.USER_NOT_FOUND.getMessage());
        }
        return user;
    }

    private Long getCurrentUserId(String token) {
        UserEntity user = getUserFromToken(token);
        return user.getId();
    }

    @Override
    public TypeServicePackageDto create(TypeServicePackageDto dto, String token) {
        Long userId = getCurrentUserId(token);

        if (typeRepo.existsByNameAndBusinessProfile_UserId(dto.getName(), userId)) {
            throw new BusinessException("Tên loại dịch vụ '" + dto.getName() + "' đã tồn tại.");
        }


        BusinessProfileEntity business = businessRepo.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy Business Profile với ID: " + userId));

        TypeServicePackageEntity entity = mapper.toEntity(dto);
        entity.setBusinessProfile(business);

        TypeServicePackageEntity savedEntity = typeRepo.save(entity);
        return mapper.toDto(savedEntity);
    }

    @Override
    public TypeServicePackageDto update(Long typeId, TypeServicePackageDto dto, String token) {
        Long userId = getCurrentUserId(token);

        TypeServicePackageEntity existingType = typeRepo.findById(typeId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy loại dịch vụ với ID: " + typeId));

        if (!existingType.getBusinessProfile().getUserId().equals(userId)) {
            throw new AccessDeniedException("Bạn không có quyền chỉnh sửa loại dịch vụ này.");
        }

        if (!existingType.getName().equals(dto.getName())) {
            boolean isDuplicate = typeRepo.existsByNameAndBusinessProfile_UserIdAndTypeIdNot(
                    dto.getName(), userId, typeId
            );
            if (isDuplicate) {
                throw new BusinessException("Tên loại dịch vụ '" + dto.getName() + "' đã được sử dụng.");
            }
        }

        existingType.setName(dto.getName());
        existingType.setDescription(dto.getDescription());

        TypeServicePackageEntity updatedEntity = typeRepo.save(existingType);
        return mapper.toDto(updatedEntity);
    }

    @Override
    public TypeServicePackageDto getById(Long typeId, String token) {
        Long userId = getCurrentUserId(token);

        TypeServicePackageEntity entity = typeRepo.findById(typeId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy loại dịch vụ với ID: " + typeId));

        if (!entity.getBusinessProfile().getUserId().equals(userId)) {
            throw new AccessDeniedException("Bạn không có quyền xem loại dịch vụ này.");
        }

        return mapper.toDto(entity);
    }

    @Override
    public List<TypeServicePackageDto> getAllByCurrentUser(String token) {
        Long userId = getCurrentUserId(token);

        return typeRepo.findByBusinessProfile_UserId(userId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long typeId, String token) {
        Long userId = getCurrentUserId(token);

        TypeServicePackageEntity entity = typeRepo.findById(typeId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy loại dịch vụ với ID: " + typeId));

        if (!entity.getBusinessProfile().getUserId().equals(userId)) {
            throw new AccessDeniedException("Bạn không có quyền xóa loại dịch vụ này.");
        }
        long packageCount = typeRepo.countServicePackagesByTypeId(typeId);

        if (packageCount > 0) {
            if (typeRepo.hasBookingsByTypeId(typeId)) {
                throw new BusinessException(
                        "Không thể xóa loại dịch vụ này vì có " + packageCount +
                                " gói dịch vụ bên trong đã được khách hàng đặt lịch. " +
                                "Vui lòng xóa hoặc chuyển các gói dịch vụ sang loại khác trước."
                );
            }


            throw new BusinessException(
                    "Không thể xóa loại dịch vụ này vì vẫn còn " + packageCount +
                            " gói dịch vụ bên trong. Vui lòng xóa các gói dịch vụ trước."
            );
        }


        typeRepo.delete(entity);
    }

    @Override
    public List<TypeServicePackageDto> getAllByUserId(Long userId) {
        return typeRepo.findByBusinessProfile_UserId(userId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }


}
