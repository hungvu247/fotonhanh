package com.fotonhanh.controller;

import com.fotonhanh.model.message.ConversationDto;
import com.fotonhanh.model.message.MessageDto;
import com.fotonhanh.model.message.SendMessageDto;
import com.fotonhanh.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping("/{bookingId}/create")
    public ConversationDto createConversation(@PathVariable Long bookingId, Authentication auth) {
        return chatService.createConversationForBooking(bookingId);
    }

    @PostMapping("/send")
    public MessageDto send(@RequestBody SendMessageDto req, Authentication authentication) {
        String username = authentication.getName();

        // Lưu message vào database
        MessageDto message = chatService.sendMessageFromUser(
                req.getBookingId(),
                username,
                req.getContent()
        );

        // Broadcast qua WebSocket để real-time
        messagingTemplate.convertAndSend(
                "/topic/chat/" + req.getBookingId(),
                message
        );

        return message;
    }

    @GetMapping("/{bookingId}/messages")
    public List<MessageDto> getMessages(@PathVariable Long bookingId, Authentication authentication) {
        return chatService.getMessages(bookingId, authentication.getName());
    }
}