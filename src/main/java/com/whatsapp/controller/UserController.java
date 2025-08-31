package com.whatsapp.controller;

import com.whatsapp.dto.ApiResponse;
import com.whatsapp.dto.ProfileUpdateRequest;
import com.whatsapp.dto.UserDto;
import com.whatsapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<UserDto>> getProfile() {
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - Fetching user profile", correlationId);
        
        UserDto user = userService.getCurrentUserProfile();
        return ResponseEntity.ok(ApiResponse.success(user));
    }
    
    @PutMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(@RequestBody @Valid ProfileUpdateRequest request) {
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - Updating user profile", correlationId);
        
        UserDto updatedUser = userService.updateUserProfile(request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updatedUser));
    }
}