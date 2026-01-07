package com.fotonhanh.service;

import com.fotonhanh.constant.BookingStatus;
import com.fotonhanh.entity.*;
import com.fotonhanh.model.message.ConversationDto;
import com.fotonhanh.model.message.MessageDto;
import com.fotonhanh.model.message.SenderDto;
import com.fotonhanh.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ConversationRepository conversationRepo;
    private final MessageRepository messageRepo;
    private final BookingRepository bookingRepo;
    private final UserRepository userRepo;



    @Transactional
    public ConversationDto createConversationForBooking(Long bookingId) {

        BookingEntity booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));


        ConversationEntity conv = conversationRepo.findByBooking_BookingId(bookingId)
                .orElseGet(() -> {
                    ConversationEntity c = ConversationEntity.builder()
                            .booking(booking)
                            .title("Trao đổi Booking #" + booking.getBookingId())
                            .createdAt(new Date())
                            .build();
                    return conversationRepo.save(c);
                });

        return ConversationDto.builder()
                .conversationId(conv.getConversationId())
                .bookingId(conv.getBooking().getBookingId())
                .title(conv.getTitle())
                .createdAt(conv.getCreatedAt())
                .build();
    }


    @Transactional
    public MessageDto sendMessageFromUser(Long bookingId, String username, String content) {

        UserEntity sender = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));


        ConversationEntity conv = conversationRepo.findByBooking_BookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Conversation not found for this booking."));


        BookingEntity booking = conv.getBooking();
        if (!isUserInBooking(sender, booking)) {
            throw new RuntimeException("Bạn không có quyền nhắn trong cuộc trò chuyện này.");
        }


        MessageEntity msg = MessageEntity.builder()
                .conversation(conv)
                .sender(sender)
                .content(content)
                .messageType("TEXT")
                .createdAt(new Date())
                .build();

        MessageEntity saved = messageRepo.save(msg);


        return MessageDto.builder()
                .messageId(saved.getMessageId())
                .sender(mapToSenderDto(sender)) // Cập nhật
                .content(saved.getContent())
                .messageType(saved.getMessageType())
                .createdAt(saved.getCreatedAt())
                .isMe(true)
                .build();
    }


    public List<MessageDto> getMessages(Long bookingId, String username) {
        UserEntity user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));


        final Long currentUserId = user.getId();

        ConversationEntity conv = conversationRepo.findByBooking_BookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        BookingEntity booking = conv.getBooking();
        if (!isUserInBooking(user, booking)) {
            throw new RuntimeException("Bạn không có quyền xem cuộc trò chuyện này.");
        }

        List<MessageEntity> messages = messageRepo
                .findByConversation_ConversationIdOrderByCreatedAtAsc(conv.getConversationId());


        return messages.stream()
                .map(m -> {

                    boolean isMe = m.getSender().getId().equals(currentUserId);

                    return MessageDto.builder()
                            .messageId(m.getMessageId())
                            .sender(mapToSenderDto(m.getSender()))
                            .content(m.getContent())
                            .messageType(m.getMessageType())
                            .createdAt(m.getCreatedAt())
                            .isMe(isMe)
                            .build();
                })
                .collect(Collectors.toList());
    }


    private boolean isUserInBooking(UserEntity user, BookingEntity booking) {

        if (booking.getCustomer() != null && booking.getCustomer().getId().equals(user.getId())) {
            return true;
        }
        if (booking.getBusinessProfile() != null &&
                booking.getBusinessProfile().getUser() != null &&
                booking.getBusinessProfile().getUser().getId().equals(user.getId())) {
            return true;
        }


        return false;
    }


    private SenderDto mapToSenderDto(UserEntity user) {

        if (user == null) {
            return null;
        }

        return SenderDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .username(user.getUsername())
                .avatarUrl(null)
                .build();
    }
}