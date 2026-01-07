package com.fotonhanh.controller;

import com.fotonhanh.model.PageResponse;
import com.fotonhanh.model.RegisterRequestDto;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.admin.AdminUserDto;
import com.fotonhanh.service.AdminUserService;
import com.fotonhanh.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminUserController {
    private final AdminUserService adminUserService;
    private final AuthService authService;

    @GetMapping
    public ResultInfo<?> list(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "20") int size,
                              @RequestParam(required = false) String keyword) {
        PageResponse<AdminUserDto> data = adminUserService.listUsers(page, size, keyword);
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(data).build();
    }

    @GetMapping("/list-create-by-admin")
    public ResultInfo<?> listAccount(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size,
                                     @RequestParam(required = false) String keyword) {
        PageResponse<AdminUserDto> data = adminUserService.listUsersCreateByAdmin(page, size, keyword);
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(data).build();
    }

    @GetMapping("/{id}")
    public ResultInfo<?> get(@PathVariable Long id) {
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).data(adminUserService.getUser(id)).build();
    }

    @PutMapping("/{id}/enable")
    public ResponseEntity<?> setEnabled(@PathVariable Long id, @RequestParam boolean enabled) {
        adminUserService.setEnabled(id, enabled);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/activate")
    public ResultInfo<?> activate(@PathVariable Long id) {
        adminUserService.activate(id);
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).message("Kích hoạt tài khoản thành công").build();
    }

    @PutMapping("/{id}/lock")
    public ResultInfo<?> lock(@PathVariable Long id) {
        adminUserService.lock(id);
        return ResultInfo.builder().status(ResultInfo.RESULT_OK).message("Khóa tài khoản thành công").build();
    }

    @PostMapping("/register")
    public ResultInfo<?> register(@RequestBody RegisterRequestDto request) {
        String msg = authService.registerByAdmin(request.getUsername(), request.getEmail(), request.getPassword());
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message(msg)
                .build();
    }

}
