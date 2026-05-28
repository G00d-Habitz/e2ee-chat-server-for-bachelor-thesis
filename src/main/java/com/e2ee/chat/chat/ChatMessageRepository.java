package com.e2ee.chat.chat;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {
    List<ChatMessage> findByChatIdOrderByTimestampAsc(String chatId);
    @Query("""
        SELECT m
        FROM ChatMessage m
        WHERE m.chatId IN :chatIds
        AND m.timestamp = (
            SELECT MAX(m2.timestamp)
            FROM ChatMessage m2
            WHERE m2.chatId = m.chatId
        )
    """)
    List<ChatMessage> findLastMessagesForChats(@Param("chatIds") List<String> chatIds);

}
