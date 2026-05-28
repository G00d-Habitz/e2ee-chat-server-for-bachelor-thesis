package com.e2ee.chat.user;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ChatUser {
    @Id
    @Column(nullable = false, unique = true)
    private String username;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    private Status status = Status.OFFLINE;
    // We use TEXT (Lob) just in case, though 256-bit keys are short.
    @Lob
    @Column(length = 1000)
    private String publicKey;
}
