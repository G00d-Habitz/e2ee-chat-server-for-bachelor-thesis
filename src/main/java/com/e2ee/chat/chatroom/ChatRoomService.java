package com.e2ee.chat.chatroom;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;

    public List<ChatRoom> findAllBySenderId(String senderId) {
        return chatRoomRepository.findAllBySenderId(senderId);
    }

    public ChatRoom findByChatIdAndSenderId(String chatId, String senderId) {
        return chatRoomRepository.findByChatIdAndSenderId(chatId, senderId).orElse(null);
    }

    public List<String> findAllRecipientsBySenderId(String senderId) {
        return chatRoomRepository.findAllRecipientIdsBySenderId(senderId);
    }

    public Optional<String> getChatRoomId(
            String senderId,
            String recipientId,
            boolean createNewIfNonExistent
    ) {
        ChatRoom chatRoom = chatRoomRepository.findBySenderIdAndRecipientId(senderId, recipientId).orElse(null);
        if (chatRoom != null) {
            return Optional.of(chatRoom.getChatId());
        } else if (createNewIfNonExistent) {
            return Optional.of(createChatId(senderId, recipientId));
        } else return Optional.empty();
    }

    private String createChatId(String senderId, String recipientId) {
        String chatId = String.format("%s_%s", senderId, recipientId);

        ChatRoom senderRecipient = ChatRoom
                .builder()
                .chatId(chatId)
                .senderId(senderId)
                .recipientId(recipientId)
                .messageStorageStrategy(MessageStorageStrategy.DATABASE)
                .build();
        ChatRoom recipientSender = ChatRoom
                .builder()
                .chatId(chatId)
                .senderId(recipientId)
                .recipientId(senderId)
                .messageStorageStrategy(MessageStorageStrategy.DATABASE)
                .build();

        chatRoomRepository.save(senderRecipient);
        chatRoomRepository.save(recipientSender);

        return chatId;

    }

    public ChatRoom editStrategy(String newStrategy, ChatRoom room) {
        if (newStrategy.equals("DATABASE")){
            room.setMessageStorageStrategy(MessageStorageStrategy.DATABASE);
        } else if (newStrategy.equals("HYBRID")) {
            room.setMessageStorageStrategy(MessageStorageStrategy.HYBRID);
        } else if (newStrategy.equals("DEVICE_ONLY")) {
            room.setMessageStorageStrategy(MessageStorageStrategy.DEVICE_ONLY);
        } else if (newStrategy.equals("VOLATILE")) {
            room.setMessageStorageStrategy(MessageStorageStrategy.VOLATILE);
        }
        return chatRoomRepository.save(room);
    }
}
