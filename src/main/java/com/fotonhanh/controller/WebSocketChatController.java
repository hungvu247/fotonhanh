package com.fotonhanh.controller;

import com.fotonhanh.model.message.MessageDto;
import com.fotonhanh.model.message.SendMessageDto;
import com.fotonhanh.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

    @MessageMapping("/chat/{bookingId}/send")
    public void sendMessage(
            @DestinationVariable Long bookingId,
            SendMessageDto request,
            Principal principal
    ) {
        if (principal == null) {
            log.error("User not authenticated");
            return;
        }

        String username = principal.getName();
        log.info("📨 User {} sending message to booking {}: {}",
                username, bookingId, request.getContent());

        try {

            MessageDto messageDto = chatService.sendMessageFromUser(
                    request.getBookingId(),
                    username,
                    request.getContent()
            );


            messageDto.setMe(false);


            messagingTemplate.convertAndSend(
                    "/topic/chat/" + bookingId,
                    messageDto
            );

            log.info("Message sent successfully to booking {}", bookingId);

        } catch (Exception e) {
            log.error("Error sending message: {}", e.getMessage(), e);


            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/errors",
                    "Failed to send message: " + e.getMessage()
            );
        }
    }

    @MessageMapping("/chat/{bookingId}/typing")
    public void sendTypingIndicator(
            @DestinationVariable Long bookingId,
            Principal principal
    ) {
        if (principal != null) {
            String username = principal.getName();
            log.debug("⌨️ User {} is typing in booking {}", username, bookingId);

            // Broadcast username của người đang gõ
            messagingTemplate.convertAndSend(
                    "/topic/chat/" + bookingId + "/typing",
                    username
            );
        }
    }
}