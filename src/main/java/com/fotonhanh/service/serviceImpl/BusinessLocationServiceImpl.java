package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.BusinessLocationEntity;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.BusinessLocationDTO;
import com.fotonhanh.model.BusinessLocationResponse;
import com.fotonhanh.repository.BusinessLocationRepository;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.service.BusinessLocationService;
import com.fotonhanh.service.PhotographerService;
import com.fotonhanh.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BusinessLocationServiceImpl implements BusinessLocationService {
    private final BusinessLocationRepository locationRepository;
    private final UserService userService;
    private final PhotographerService businessProfileService;
    private BusinessProfileRepository businessProfileRepository;

    private void unsetOldPrimaryAddress(BusinessLocationEntity location) {
        if (Boolean.TRUE.equals(location.getPrimaryAddress())) {

            // Tìm địa chỉ chính cũ của User
            locationRepository.findByUserAndPrimaryAddressTrue(location.getUser()).ifPresent(oldPrimary -> {
                // Chỉ tắt cờ nếu địa chỉ chính cũ KHÔNG phải là địa chỉ đang được lưu/cập nhật
                if (location.getId() == null || !oldPrimary.getId().equals(location.getId())) {
                    oldPrimary.setPrimaryAddress(false);
                    locationRepository.save(oldPrimary);
                }
            });

            // TƯƠNG TỰ VỚI BUSINESS PROFILE (Nếu cần)
            // Nếu bạn muốn primary address là duy nhất cho mỗi BusinessProfile:
            if (location.getBusinessProfile() != null) {
                locationRepository.findByBusinessProfileAndPrimaryAddressTrue(location.getBusinessProfile()).ifPresent(oldPrimary -> {
                    if (location.getId() == null || !oldPrimary.getId().equals(location.getId())) {
                        oldPrimary.setPrimaryAddress(false);
                        locationRepository.save(oldPrimary);
                    }
                });
            }
        }
    }

    @Override
    @Transactional
    public BusinessLocationEntity setPrimaryLocation(Long locationId, String username) {
        // 1. Tìm địa điểm cần đặt làm chính
        BusinessLocationEntity locationToSetPrimary = locationRepository.findById(locationId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy địa điểm với ID: " + locationId));

        // 2. KIỂM TRA QUYỀN SỞ HỮU (Security Check)
        // Lưu ý: So sánh ID user hoặc username để đảm bảo an toàn
        if (!locationToSetPrimary.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("Bạn không có quyền thay đổi địa chỉ này.");
        }

        // 3. QUÉT SẠCH: Set tất cả các địa chỉ khác của user này về false
        // Chỉ trừ lại cái locationId hiện tại
        locationRepository.unsetOtherPrimaryAddresses(
                locationToSetPrimary.getUser().getId(),
                locationId
        );

        // 4. Set cái hiện tại thành true (nếu nó chưa phải là true)
        if (!Boolean.TRUE.equals(locationToSetPrimary.getPrimaryAddress())) {
            locationToSetPrimary.setPrimaryAddress(true);
            // Lưu lại
            return locationRepository.save(locationToSetPrimary);
        }

        return locationToSetPrimary;
    }

    @Override
    @Transactional
    public BusinessLocationDTO createLocation(BusinessLocationDTO request, String username) {

        UserEntity user;
        BusinessProfileEntity businessProfile = null;
        user = userService.getUserByUserName(username);

        if (user == null) {
            throw new NoSuchElementException("Không tìm thấy người dùng (User) hợp lệ từ token.");
        }
        Optional<BusinessLocationEntity> existingLocation = locationRepository.findByPhoneAndProvinceAndDistrictAndWardAndAddressLine(
                request.getPhone(), request.getProvince(), request.getDistrict(), request.getWard(), request.getAddressLine());

        if (existingLocation.isPresent()) {
            throw new IllegalArgumentException("Địa điểm kinh doanh này đã tồn tại: trùng số điện thoại và toàn bộ địa chỉ.");
        }
        BusinessLocationEntity location = new BusinessLocationEntity();

        location.setPhone(request.getPhone());
        location.setProvince(request.getProvince());
        location.setDistrict(request.getDistrict());
        location.setWard(request.getWard());
        location.setAddressLine(request.getAddressLine());
        location.setPrimaryAddress(request.getPrimaryAddress());
        if (request.getIsUser()) {

            location.setBusinessProfile(null);
        } else {

            location.setBusinessProfile(user.getBusinessProfile());
        }
        location.setUser(user);
        unsetOldPrimaryAddress(location);
        locationRepository.save(location);
        return request;
    }


    @Override
    public BusinessLocationEntity getLocationById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy địa điểm kinh doanh với ID: " + id));
    }


    @Override
    @Transactional
    public void deleteLocation(Long id, String userName) {
        BusinessLocationEntity locationToDelete = locationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy địa điểm kinh doanh với ID: " + id));
        if (Boolean.TRUE.equals(locationToDelete.getPrimaryAddress())) {
            throw new IllegalArgumentException("Không thể xóa địa điểm kinh doanh mặc định (Primary Address). Vui lòng chọn một địa điểm khác làm mặc định trước khi xóa.");
        }

        locationRepository.deleteById(id);
    }

    @Override
    public List<BusinessLocationEntity> getLocationsByUsername(String username) throws NoSuchElementException {
        UserEntity user = userService.getUserByUserName(username);
        return locationRepository.findByUser(user);
    }

    @Override
    public List<BusinessLocationEntity> getLocationsByUser(UserEntity user) {
        return locationRepository.findByUser(user);
    }

    private void checkOwnership(BusinessLocationEntity location, String username) {
        if (location.getUser() == null || !location.getUser().getFullName().equals(username)) {
            throw new IllegalArgumentException("Bạn không có quyền truy cập hoặc chỉnh sửa địa chỉ này.");
        }
    }

    @Override
    public BusinessLocationEntity updateLocation(Long id, BusinessLocationDTO locationDTO, String username) {
        BusinessLocationEntity existingLocation = getLocationById(id);
        checkOwnership(existingLocation, username);
        existingLocation.setPhone(locationDTO.getPhone());
        existingLocation.setProvince(locationDTO.getProvince());
        existingLocation.setDistrict(locationDTO.getDistrict());
        existingLocation.setWard(locationDTO.getWard());
        existingLocation.setAddressLine(locationDTO.getAddressLine());
        existingLocation.setPrimaryAddress(locationDTO.getPrimaryAddress());
        existingLocation.setUpdatedAt(new Date());
        return locationRepository.save(existingLocation);
    }

    public List<BusinessLocationResponse> getLocationByUser(Long id) {
        UserEntity user = userService.getUserById(id);

        return locationRepository.findByUser(user)
                .stream()
                .map(location -> BusinessLocationResponse.builder()
                        .id(location.getId())
                        .phone(location.getPhone())
                        .province(location.getProvince())
                        .district(location.getDistrict())
                        .ward(location.getWard())
                        .addressLine(location.getAddressLine())
                        .primaryAddress(location.getPrimaryAddress())
                        .updatedAt(location.getUpdatedAt())
                        .build())
                .toList();
    }

}
