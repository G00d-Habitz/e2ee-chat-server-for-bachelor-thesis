package com.e2ee.chat.user;

import com.e2ee.chat.dto.FriendDto;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;

@Controller
public class ChatUserController {

    private final ChatUserService userService;

    public ChatUserController(ChatUserService userService) {
        this.userService = userService;
    }

    @MessageMapping("/user.connectUser")
    @SendTo("/topic/public")
    public ChatUser connectUser(@Payload ChatUser user) {
        return userService.connectUser(user);
    }

    //TODO: To wysyła całego usera na topic public, czyli łącznie z hasłem, tu powinno być DTO
    @MessageMapping("/user.disconnectUser")
    @SendTo("/topic/public")
    public ChatUser disconnectUser(@Payload ChatUser user) {
        return userService.disconnectUser(user);
    }

    @PostMapping("/register")
    @ResponseBody
    public ResponseEntity<ChatUser> registerUser(@RequestBody ChatUser user) {
        try {
            return ResponseEntity.ok(userService.registerUser(user));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<ChatUser>> findAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @GetMapping("/users/active")
    public ResponseEntity<List<ChatUser>> findConnectedUsers() {
        return ResponseEntity.ok(userService.findConnectedUsers());
    }

    @GetMapping("/friends")
    public ResponseEntity<List<FriendDto>> findFriends(Principal principal) {
        return ResponseEntity.ok(userService.findAllFriends(principal.getName()));

    }

    @GetMapping("/me")
    public ResponseEntity<ChatUser> findMe(Principal principal) {
        return ResponseEntity.ok(userService.findUserByName(principal.getName()));
    }
}
