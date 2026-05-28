package com.e2ee.chat.dto;

import com.e2ee.chat.chatroom.MessageStorageStrategy;
import com.e2ee.chat.user.Status;

public record ChatRoomDetailsDto(
        String recipientUsername,
        Status status,
        MessageStorageStrategy messageStorageStrategy
) {
}
