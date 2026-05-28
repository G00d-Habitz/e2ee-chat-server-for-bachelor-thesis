package com.e2ee.chat.dto;

import com.e2ee.chat.user.Status;

public record ChatUserDto(
        String username,
        Status status,
        String publicKey
) {
}
