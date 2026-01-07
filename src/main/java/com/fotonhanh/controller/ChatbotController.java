package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/api/chatbot")
public class ChatbotController {
    private final ChatbotService chatbotService;

    @PostMapping("/chat")
    public ResultInfo<?> chat(@RequestBody Map<String, String> payload) {
        try {
            if (payload == null || !payload.containsKey("message") || payload.get("message").isBlank()) {
                return ResultInfo.builder()
                        .status(ResultInfo.RESULT_NOK)
                        .message("Vui lòng nhập câu hỏi hợp lệ.")
                        .build();
            }
            String botResponse = chatbotService.answer(payload);
            return ResultInfo.builder()
                    .status(ResultInfo.RESULT_OK)
                    .data(Map.of("reply", botResponse))
                    .build();
        } catch (Exception e) {
            return ResultInfo.builder()
                    .status(ResultInfo.RESULT_OK)
                    .data(Map.of("reply", "Hệ thống đang bận, vui lòng thử lại sau."))
                    .build();
        }
    }
}
