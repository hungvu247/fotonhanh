package com.fotonhanh.model.message;

import lombok.Data;

@Data
public class SendMessageDto {
    private Long bookingId;

    private String content;
}
