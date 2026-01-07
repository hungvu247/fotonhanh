package com.fotonhanh.controller;

import com.fotonhanh.model.ApplicationSummaryDTO;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.SearchVerificationApplicationDto;
import com.fotonhanh.model.studio.StudioRegistrationRequest;
import com.fotonhanh.service.ApplicationService;
import com.fotonhanh.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final JwtUtil jwtUtil;

    @PostMapping("/submit")
    public ResultInfo<?> submitApplication(@Valid @RequestBody com.fotonhanh.model.ApplicationRequestDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        applicationService.submitApplication(dto, currentUsername);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Đã nộp đơn thành công, vui lòng chờ xét duyệt.")
                .build();
    }

    @PostMapping("/my-applications")
    public ResultInfo<List<ApplicationSummaryDTO>> searchMyApplications(@RequestBody SearchVerificationApplicationDto filter,
                                                                        Principal principal) {
        List<ApplicationSummaryDTO> data = applicationService.searchMyApplications(filter, principal.getName());
        return ResultInfo.<List<ApplicationSummaryDTO>>builder()
                .status(ResultInfo.RESULT_OK)
                .data(data)
                .build();
    }

    @PostMapping(
            value = "/update-studio",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ResultInfo<?>> updateStudio(
            @RequestPart("request") StudioRegistrationRequest request,
            @RequestPart(value = "files", required = false)
            List<MultipartFile> files,
            @RequestHeader("Authorization") String token
    ) throws IOException {
        String username = jwtUtil.getUsernameFromToken(token);
        applicationService.updateStudioApplication(
                request,
                username,
                files
        );

        return ResponseEntity.ok(
                ResultInfo.builder()
                        .status(ResultInfo.RESULT_OK)
                        .message("Đã gửi yêu cầu cập nhật studio, chờ admin duyệt")
                        .build()
        );
    }


}