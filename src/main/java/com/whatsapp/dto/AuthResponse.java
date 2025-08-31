package com.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.whatsapp.entity.User;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponse(
    @JsonProperty("token") String token,
    @JsonProperty("refreshToken") String refreshToken,
    @JsonProperty("userId") Long userId,
    @JsonProperty("username") String username,
    @JsonProperty("expiresAt") LocalDateTime expiresAt,
    @JsonProperty("message") String message,
    @JsonProperty("otpDestination") String otpDestination
) {
    public static AuthResponse forPasswordLogin(String token, String refreshToken, UserDto user) {
        return new AuthResponse(token, refreshToken, user.id(), user.username(), 
                LocalDateTime.now().plusMinutes(20), null, null);
    }
    
    public static AuthResponse forOtpRequest(String message, String destination) {
        return new AuthResponse(null, null, null, null, null, message, destination);
    }
}