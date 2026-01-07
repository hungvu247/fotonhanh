package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.studio.DuplicateCheckDTO;
import com.fotonhanh.model.studio.StudioRegistrationRequest;
import com.fotonhanh.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/studios")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class StudioRegistrationController {
    private final ApplicationService applicationService;

    private String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : null;
    }

    @PostMapping("/validate")
    public ResultInfo<DuplicateCheckDTO> validate(@RequestBody StudioRegistrationRequest request) {
        DuplicateCheckDTO result = applicationService.validateStudioRegistration(request, currentUsername());
        return ResultInfo.<DuplicateCheckDTO>builder()
                .status(ResultInfo.RESULT_OK)
                .data(result)
                .build();
    }

    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ResultInfo<?>> register(
            @RequestPart("request") StudioRegistrationRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) throws IOException {

        DuplicateCheckDTO check =
                applicationService.validateStudioRegistration(request, currentUsername());

        if (check.hasAnyDuplicate()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ResultInfo.builder()
                            .status(ResultInfo.RESULT_NOK_CONFLICT)
                            .message("Thông tin bị trùng, vui lòng kiểm tra.")
                            .data(check)
                            .build());
        }

        applicationService.submitStudioRegistration(request, currentUsername(), files);

        return ResponseEntity.ok(ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Gửi đơn đăng ký tiệm ảnh thành công, vui lòng chờ duyệt.")
                .build());
    }

    @PostMapping(
            value = "/update-studio",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ResultInfo<?>> updateStudio(
            @RequestPart("request") StudioRegistrationRequest request,
            @RequestPart(value = "files", required = false)
            List<MultipartFile> files
    ) throws IOException {

        applicationService.updateStudioApplication(
                request,
                currentUsername(),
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
