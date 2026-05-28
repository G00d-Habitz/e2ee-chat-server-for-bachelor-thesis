package com.e2ee.chat.chat;

import com.e2ee.chat.chatroom.ChatRoom;
import com.e2ee.chat.chatroom.ChatRoomService;
import com.e2ee.chat.chatroom.MessageStorageStrategy;
import com.e2ee.chat.user.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomService chatRoomService;


    public ChatMessage saveMessage(ChatMessage chatMessage) {
        String chatRoom = chatRoomService.getChatRoomId(chatMessage.getSenderId(), chatMessage.getRecipientId(), true)
                .orElseThrow();

        chatMessage.setChatId(chatRoom);

        return chatMessageRepository.save(chatMessage);
    }

    public List<ChatMessage> findChatMessagesByTimeAscending(String senderId, String recipientId) {
        String chatRoomId = chatRoomService.getChatRoomId(senderId, recipientId, false).orElse(null);
        return chatRoomId != null ? chatMessageRepository.findByChatIdOrderByTimestampAsc(chatRoomId) : Collections.emptyList();
    }

    public List<ChatMessage> findLastMessagesForChatIds(List<String> chatIds) {
        return chatMessageRepository.findLastMessagesForChats(chatIds);
    }

    public ChatMessage processMessage(ChatMessage chatMessage) {
        String chatRoomId = chatRoomService.getChatRoomId(chatMessage.getSenderId(), chatMessage.getRecipientId(), true).orElse(null);
        ChatRoom chatRoom = chatRoomService.findByChatIdAndSenderId(chatRoomId, chatMessage.getSenderId());
        if (chatRoom.getMessageStorageStrategy() == MessageStorageStrategy.DATABASE){
            chatMessage.setId(null);
            return saveMessage(chatMessage);
        } else if (chatRoom.getMessageStorageStrategy() == MessageStorageStrategy.HYBRID) {
            // TODO implement
            chatMessage.setId(null);
            return saveMessage(chatMessage);
        } else return chatMessage; // DEVICE-ONLY and VOLATILE
    }
}
