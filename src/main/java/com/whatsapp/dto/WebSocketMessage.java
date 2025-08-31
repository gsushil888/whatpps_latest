package com.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record WebSocketMessage(
    String type, // MESSAGE, CALL, STATUS_UPDATE
    String senderId,
    String senderName,
    String receiverId,
    String content,
    LocalDateTime timestamp,
    String callType, // AUDIO, VIDEO
    String callStatus // INITIATING, RINGING, ANSWERED, REJECTED, ENDED
) {}