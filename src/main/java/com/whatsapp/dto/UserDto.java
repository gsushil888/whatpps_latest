package com.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserDto(
    Long id,
    String username,
    String email,
    String mobile,
    String profileImage,
    String status,
    Boolean notificationsEnabled,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}