package com.e2ee.chat.dto;

import com.e2ee.chat.chat.ChatMessage;
import com.e2ee.chat.chatroom.ChatRoom;
import com.e2ee.chat.user.ChatUser;

public class MultiMapper {

    public static ChatRoomDetailsDto toDto(ChatUser user, ChatRoom room) {
        return  new ChatRoomDetailsDto(
                user.getUsername(),
                user.getStatus(),
                room.getMessageStorageStrategy()
        );
    }

    public static ChatUserDto toDto(ChatUser user) {
        return new ChatUserDto(
                user.getUsername(),
                user.getStatus(),
                user.getPublicKey());
    }

    public static ChatMessageDto toDto(ChatMessage message) {
	    if (message == null) return null;
        return new ChatMessageDto(
                message.getId(),
                message.getSenderId(),
                message.getRecipientId(),
                message.getContent(),
                message.getTimestamp());
    }

    public static FriendDto toDto(ChatUser user, ChatMessage message) {
        return new FriendDto(
                user.getUsername(),
                user.getStatus(),
                toDto(message),
                user.getPublicKey());
    }
}
