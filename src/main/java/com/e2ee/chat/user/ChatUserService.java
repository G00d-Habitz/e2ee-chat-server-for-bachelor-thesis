package com.e2ee.chat.user;

import com.e2ee.chat.chat.ChatMessage;
import com.e2ee.chat.chat.ChatMessageService;
import com.e2ee.chat.chatroom.ChatRoomService;
import com.e2ee.chat.dto.FriendDto;
import com.e2ee.chat.chatroom.ChatRoom;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

import static com.e2ee.chat.dto.MultiMapper.toDto;

@Service
public class ChatUserService implements UserDetailsService {

    private final ChatUserRepository chatUserRepository;
    private final ChatRoomService chatRoomService;
    private  final ChatMessageService chatMessageService;

    private final PasswordEncoder passwordEncoder;

    public ChatUserService(ChatUserRepository chatUserRepository, ChatRoomService chatRoomService, ChatMessageService chatMessageService, PasswordEncoder passwordEncoder) {
        this.chatUserRepository = chatUserRepository;
        this.chatRoomService = chatRoomService;
        this.chatMessageService = chatMessageService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @NullMarked
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // TODO: Null pointer
        ChatUser chatUser = chatUserRepository.findByUsername(username).orElse(null);
        return User.builder()
                .username(chatUser.getUsername())
                .password(chatUser.getPassword())

                .build();
    }

    public ChatUser connectUser(ChatUser chatUser) {
        var actualUser = chatUserRepository.findByUsername(chatUser.getUsername())
                .orElseThrow(() -> new RuntimeException("User does not exist in the database"));

        actualUser.setStatus(Status.ONLINE);

        return chatUserRepository.save(actualUser);
    }

    public ChatUser disconnectUser(ChatUser chatUser) {
        var actualUser = chatUserRepository.findByUsername(chatUser.getUsername()).orElse(null);
        if (actualUser != null) {
            chatUser.setStatus(Status.OFFLINE);
            return chatUserRepository.save(chatUser);
        } else {
            throw new RuntimeException("The user does not exist");
        }
    }

    public ChatUser findUserByName(String username) {
        return chatUserRepository.findByUsername(username).orElse(null);
    }

    public List<ChatUser> findConnectedUsers() {return chatUserRepository.findAllByStatus(Status.ONLINE);}

    public  List<ChatUser> findAllUsers() {return chatUserRepository.findAll();}

    public List<FriendDto> findAllFriends(String currentUser) {
        List<ChatRoom> userChatRooms = chatRoomService.findAllBySenderId(currentUser);

        if (userChatRooms.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> friendUsernames = userChatRooms.stream()
                .map(ChatRoom::getRecipientId)
                .toList();

        List<String> activeChatIds = userChatRooms.stream()
                .map(ChatRoom::getChatId)
                .toList();

        List<ChatUser> friends = chatUserRepository.findAllByUsernameIn(friendUsernames);

        Map<String, ChatUser> friendMap = friends.stream()
                .collect(Collectors.toMap(ChatUser::getUsername, u -> u));

        List<ChatMessage> lastMessages = chatMessageService.findLastMessagesForChatIds(activeChatIds);

        Map<String, ChatMessage> lastMessageMap = lastMessages.stream()
                .collect(Collectors.toMap(ChatMessage::getChatId, m -> m));

        return userChatRooms.stream()
                .map(room -> {
                    ChatUser friend = friendMap.get(room.getRecipientId());
                    ChatMessage msg = lastMessageMap.get(room.getChatId());

                    if (friend == null) return null;

                    return toDto(friend, msg);
                })
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    public ChatUser registerUser(ChatUser user) throws Exception {
        String password = user.getPassword();
        if (password.length() < 12) throw new Exception("Password must be at least 12 characters long");
        if (password.toLowerCase().equals(password)
        || password.toUpperCase().equals(password)) throw new Exception("Password must contain both uppercase and lowercase letters");
        if (password.length() == password.replaceAll("\\d", "").length()) throw new Exception("Password must contain at least one number");
        if (!password.matches(".*[^a-zA-Z0-9].*")) throw new Exception("Password must contain at least one special character such as: ! @ # $ % ^ & * ( ) _ + - = { } [ ] : ; \" ' < > , . ? /");

        if (user.getPublicKey() == null || user.getPublicKey().isBlank()) {
            throw new Exception("Public Key is required for End-to-End Encryption");
        }

        user.setStatus(Status.OFFLINE);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return chatUserRepository.save(user);
    }
}
