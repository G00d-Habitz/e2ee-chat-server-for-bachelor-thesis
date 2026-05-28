package com.e2ee.chat.chat;

import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageService chatMessageService;


    //TODO: DTO!
    @MessageMapping("/chat")
    public void processMessage(@Payload ChatMessage chatMessage,
                               Principal principal) {
        chatMessage.setSenderId(principal.getName());
        ChatMessage savedMessage = chatMessageService.processMessage(chatMessage);
        messagingTemplate.convertAndSendToUser(
                chatMessage.getRecipientId(), "/queue/messages",
                savedMessage
        );
        messagingTemplate.convertAndSendToUser(
                chatMessage.getSenderId(), "/queue/messages",
                savedMessage
        );
    }

    @GetMapping("/messages/{senderId}/{recipientId}")
    public ResponseEntity<List<ChatMessage>> findChatMessages(
            @PathVariable String senderId,
            @PathVariable String recipientId) {
        return ResponseEntity
                .ok(chatMessageService.findChatMessagesByTimeAscending(senderId, recipientId));
    }

}
