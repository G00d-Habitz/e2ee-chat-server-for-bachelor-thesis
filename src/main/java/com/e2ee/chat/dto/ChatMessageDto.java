package com.e2ee.chat.dto;

import java.util.Date;

public record ChatMessageDto(
        String id,
        String senderId,
        String recipientId,
        String content,
        Date timestamp
) {
}
