package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class EmailController {
    private final EmailService emailService;

    @GetMapping("/send")
    public ResultInfo<?> send() {
        emailService.sendEmail("vinhnguyen11092003@gmail.com", "Test", "Test");
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("OK")
                .build();
    }
}
