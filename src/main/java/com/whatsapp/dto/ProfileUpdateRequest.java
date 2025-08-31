package com.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProfileUpdateRequest(
    String profileImage,
    @Size(max = 100, message = "Status must be less than 100 characters") String status,
    Boolean notificationsEnabled,
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters") String username
) {}