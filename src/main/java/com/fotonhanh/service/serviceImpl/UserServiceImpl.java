package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.constant.RoleType;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.RoleEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.mapper.PhotographerMapper;
import com.fotonhanh.model.PhotographerDTO;
import com.fotonhanh.model.booking.SelectUserDto;
import com.fotonhanh.model.common.DuplicateProfileException;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PhotographerMapper photographerMapper;
    private final BusinessProfileRepository businessProfileRepository;

    @Override
    public UserEntity getUserByUserName(String userName) {
        return userRepository.getFirstByUsername(userName);
    }

    @Override
    public UserEntity getUserById(Long id) {
        return userRepository.getFirstById(id);
    }


    @Cacheable(value = "userRoles", key = "#username")
    @Override
    public Set<String> getRoleNames(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getRoles()
                .stream()
                .map(RoleEntity::getName)
                .collect(Collectors.toSet());
    }

    @Override
    public PhotographerDTO getProfile(String username) {
        UserEntity photographerEntity = (UserEntity) userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Photographer not found with id=" + username));
        return photographerMapper.toDto(photographerEntity);
    }

    @Override
    @Transactional
    public void updateMyProfile(String username, PhotographerDTO updateDTO) {
        UserEntity userEntity = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng: " + username));
        Optional<UserEntity> existingUser = userRepository.findDuplicateUser(
                updateDTO.getFullName(),
                updateDTO.getAddress(),
                updateDTO.getDistrict(),
                updateDTO.getProvince(),
                userEntity.getId()
        );

        if (existingUser.isPresent()) {
            throw new DuplicateProfileException("Tên và địa chỉ này đã được sử dụng bởi một tài khoản khác.");
        }
        userEntity.setFullName(updateDTO.getFullName());
        userEntity.setPhone(updateDTO.getPhone());
        BusinessProfileEntity businessProfile = userEntity.getBusinessProfile();
        if (businessProfile == null) {
            businessProfile = new BusinessProfileEntity();
            businessProfile.setUser(userEntity);
        }
        businessProfile.setName(updateDTO.getFullName());
        businessProfile.setAddress(updateDTO.getAddress());
        businessProfile.setDistrict(updateDTO.getDistrict());
        businessProfile.setProvince(updateDTO.getProvince());
        businessProfile.setPortfolioIntro(updateDTO.getPortfolioIntro());
        businessProfileRepository.save(businessProfile);
    }

    @Override
    public List<SelectUserDto> getProvideServiceForSelect() {
        List<String> roles = List.of(RoleType.ROLE_PHOTOGRAPHER.name(), RoleType.ROLE_STUDIO.name());
        return userRepository.getProvideServiceForSelect(roles);
    }

    @Override
    public Double getBalance(String username) {
        UserEntity data = userRepository.getFirstByUsername(username);
        return data.getAccountBalance();
    }
}
