package com.whatsapp.controller;

import com.whatsapp.dto.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@Slf4j
@RequiredArgsConstructor
public class WebSocketController {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public WebSocketMessage sendMessage(@Payload WebSocketMessage message) {
        log.info("Received message: {}", message);
        return message;
    }
    
    @MessageMapping("/private-chat")
    public void sendPrivateMessage(@Payload WebSocketMessage message) {
        log.info("Received private message: {}", message);
        messagingTemplate.convertAndSendToUser(
            message.receiverId(), 
            "/queue/private", 
            message
        );
    }
    
    @MessageMapping("/call")
    public void handleCall(@Payload WebSocketMessage message) {
        log.info("Received call request: {}", message);
        messagingTemplate.convertAndSendToUser(
            message.receiverId(), 
            "/queue/call", 
            message
        );
    }
}