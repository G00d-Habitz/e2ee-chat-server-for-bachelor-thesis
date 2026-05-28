package com.e2ee.chat.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatUserRepository extends JpaRepository<ChatUser, String> {
    Optional<ChatUser> findByUsername(String username);

    List<ChatUser> findAllByStatus(Status status);

    List<ChatUser> findAllByUsernameIn(List<String> usernames);
}
