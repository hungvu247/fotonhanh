package com.fotonhanh.service;

import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.admin.AdminUserDto;

public interface AdminUserService {
    PageResponse<AdminUserDto> listUsers(int page, int size, String keyword);

    PageResponse<AdminUserDto> listUsersCreateByAdmin(int page, int size, String keyword);
    AdminUserDto getUser(Long id);
    void setEnabled(Long id, boolean enabled);
    void activate(Long id);
    void lock(Long id);
}
