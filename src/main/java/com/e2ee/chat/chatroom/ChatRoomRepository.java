package com.e2ee.chat.chatroom;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, String> {
    Optional<ChatRoom> findBySenderIdAndRecipientId(String senderId, String recipientId);
    List<ChatRoom> findAllBySenderId(String senderId);
    @Query("SELECT c.recipientId FROM ChatRoom c Where c.senderId = :senderId")
    List<String> findAllRecipientIdsBySenderId(@Param("senderId") String senderId);

    Optional<ChatRoom> findByChatIdAndSenderId(String chatId, String senderId);
}
