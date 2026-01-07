package com.fotonhanh.controller;

import com.fotonhanh.model.PhotographerDTO;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.UserService;
import com.fotonhanh.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @GetMapping("/profile")
    public ResultInfo<?> getById() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        PhotographerDTO data = userService.getProfile(currentUsername);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .message("OK")
                .build();
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateMyProfile(
            @RequestHeader("Authorization") String token,
            @RequestBody @Valid PhotographerDTO updateData
    ) {
        try {
            String username = jwtUtil.getUsernameFromToken(token);
            userService.updateMyProfile(username, updateData);
            return ResponseEntity.ok(Map.of("message", "Cập nhật hồ sơ thành công!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/get-provider-for-select")
    public ResultInfo<?> getProvideServiceForSelect() {
        return ResultInfo.builder()
                .data(userService.getProvideServiceForSelect())
                .status(ResultInfo.RESULT_OK)
                .build();
    }
}
