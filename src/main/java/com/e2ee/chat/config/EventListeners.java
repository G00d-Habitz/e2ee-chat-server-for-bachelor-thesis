package com.e2ee.chat.config;

import com.e2ee.chat.user.ChatUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Service
public class EventListeners {

    @Autowired
    private ChatUserService userService;

    @EventListener
    public void onDisconnectEvent(SessionDisconnectEvent event) {
        userService.disconnectUser(userService.findUserByName(event.getUser().getName()));
    }
    @EventListener
    public void onConnectEvent(SessionConnectEvent event) {
        userService.connectUser(userService.findUserByName(event.getUser().getName()));
    }
}
