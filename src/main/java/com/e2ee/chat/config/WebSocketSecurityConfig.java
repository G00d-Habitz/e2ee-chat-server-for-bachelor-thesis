package com.e2ee.chat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

@Configuration
@EnableWebSocketSecurity
public class WebSocketSecurityConfig {

    @Bean
    AuthorizationManager<Message<?>> messageAuthorizationManager(MessageMatcherDelegatingAuthorizationManager.Builder messages) {
        messages
                // THE SPY RULE
                .simpSubscribeDestMatchers("/user/{username}/**").access((authentication, context) -> {
                    String currentUserName = authentication.get().getName();
                    String targetUserName = context.getVariables().get("username");
                    return new AuthorizationDecision(currentUserName.equals(targetUserName));
                })
                .anyMessage().authenticated();

        return messages.build();
    }

    // In Spring 6, we disable CSRF for WebSockets by providing a no-op manager
    @Bean("csrfChannelInterceptor")
    public org.springframework.messaging.support.ChannelInterceptor csrfChannelInterceptor() {
        return new org.springframework.messaging.support.ChannelInterceptor() {};
    }
}
