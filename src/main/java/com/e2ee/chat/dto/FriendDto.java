package com.e2ee.chat.dto;

import com.e2ee.chat.user.Status;

public record FriendDto(
        String username,
        Status status,
        ChatMessageDto chatMessageDto,
        String publicKey

) {
}
