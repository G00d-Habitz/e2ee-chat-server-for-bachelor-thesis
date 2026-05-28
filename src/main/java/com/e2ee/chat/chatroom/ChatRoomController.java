package com.e2ee.chat.chatroom;

import com.e2ee.chat.dto.ChatRoomDetailsDto;
import com.e2ee.chat.user.ChatUser;
import com.e2ee.chat.user.ChatUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

import static com.e2ee.chat.dto.MultiMapper.toDto;

@RestController
public class ChatRoomController {

    private final ChatRoomService chatRoomService;
    private final ChatUserService chatUserService;

    public ChatRoomController(ChatRoomService chatRoomService, ChatUserService chatUserService) {
        this.chatRoomService = chatRoomService;
        this.chatUserService = chatUserService;
    }

    @GetMapping("/chatRooms/{senderId}")
    public List<ChatRoom> findAllBySenderId(@PathVariable String senderId) {
        return chatRoomService.findAllBySenderId(senderId);
    }

    @GetMapping("/chatRoomDetails/{recipientId}")
    public ResponseEntity<ChatRoomDetailsDto> findByChatId(@PathVariable String recipientId, Principal principal) {
        ChatRoom room = chatRoomService.findByChatIdAndSenderId(String.format("%s_%s", principal.getName(), recipientId), principal.getName());
        ChatUser recipient = chatUserService.findUserByName(room.getRecipientId());
        return ResponseEntity.ok(toDto(recipient, room));
    }

    @PostMapping("/chatRoomDetails/{recipientId}/edit/{newStrategy}")
    public ResponseEntity<ChatRoomDetailsDto> editMessageStrategy(@PathVariable String recipientId, @PathVariable String newStrategy, Principal principal) {
        ChatRoom room = chatRoomService.findByChatIdAndSenderId(String.format("%s_%s", principal.getName(), recipientId), principal.getName());
        room = chatRoomService.editStrategy(newStrategy, room);
        ChatUser recipient = chatUserService.findUserByName(room.getRecipientId());
        return ResponseEntity.ok(toDto(recipient, room));
    }
}
