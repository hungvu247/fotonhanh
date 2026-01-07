package com.fotonhanh.model.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageDto {
    private Long messageId;
    private SenderDto sender;
    private String content;
    private String messageType;
    private Date createdAt;
    private boolean isMe;
}
