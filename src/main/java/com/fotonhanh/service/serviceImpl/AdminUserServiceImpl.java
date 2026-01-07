package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.RoleEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.admin.AdminUserDto;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AdminUserServiceImpl implements AdminUserService {
    private final UserRepository userRepository;

    @Override
    public PageResponse<AdminUserDto> listUsers(int page, int size, String keyword) {
        Page<UserEntity> p = userRepository.findAll(PageRequest.of(page, size));
        return PageResponse.<AdminUserDto>builder()
                .content(p.getContent().stream().map(this::toDto).collect(Collectors.toList()))
                .pageNumber(p.getNumber())
                .pageSize(p.getSize())
                .totalPages(p.getTotalPages())
                .totalElements(p.getTotalElements())
                .build();
    }
    @Override
    public PageResponse<AdminUserDto> listUsersCreateByAdmin(int page, int size, String keyword) {
        // Gọi hàm custom query
        Page<UserEntity> p = userRepository.findUsersCreatedBySystemAdmin(keyword, PageRequest.of(page, size));

        // Map Entity sang DTO và trả về response
        return PageResponse.<AdminUserDto>builder()
                .content(p.getContent().stream().map(this::toDto).collect(Collectors.toList()))
                .pageNumber(p.getNumber())
                .pageSize(p.getSize())
                .totalPages(p.getTotalPages())
                .totalElements(p.getTotalElements())
                .build();
    }
    @Override
    public AdminUserDto getUser(Long id) {
        UserEntity u = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        return toDto(u);
    }

    @Override
    public void setEnabled(Long id, boolean enabled) {
        UserEntity u = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        u.setEnabled(enabled);
        userRepository.save(u);
    }

    @Override
    public void activate(Long id) {
        setEnabled(id, true);
    }

    @Override
    public void lock(Long id) {
        setEnabled(id, false);
    }

    private AdminUserDto toDto(UserEntity u) {
        Set<String> roles = u.getRoles() == null ? Set.of() : u.getRoles().stream().map(RoleEntity::getName).collect(Collectors.toSet());
        return AdminUserDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .enabled(u.getEnabled())
                .roles(roles)
                .businessName(u.getBusinessProfile() != null ? u.getBusinessProfile().getName() : null)
                .build();
    }
}
