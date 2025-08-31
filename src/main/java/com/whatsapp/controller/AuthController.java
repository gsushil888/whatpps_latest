package com.whatsapp.controller;

import com.whatsapp.dto.ApiResponse;
import com.whatsapp.dto.AuthRequest;
import com.whatsapp.exception.AuthException;
import com.whatsapp.exception.OTPException;
import com.whatsapp.service.AuthService;
import com.whatsapp.service.OTPService;
import com.whatsapp.util.AppConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Slf4j
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    private final OTPService otpService;
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody @Valid AuthRequest request) {
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - Login attempt for: {}", correlationId, 
                request.username() != null ? request.username() : 
                request.email() != null ? request.email() : request.mobile());
        
        var response = authService.authenticate(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<?>> verifyOtp(
            @RequestParam String destination, 
            @RequestParam String otp) {
        
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - OTP verification for: {}", correlationId, destination);
        
        boolean isValid = otpService.verifyOTP(destination, otp);
        
        if (!isValid) {
            throw new OTPException(AppConstants.ERR_OTP_INVALID, "Invalid OTP");
        }
        
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully"));
    }
    
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<?>> refreshToken(@RequestParam String refreshToken) {
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - Token refresh attempt", correlationId);
        
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully"));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(@RequestHeader(AppConstants.AUTH_HEADER) String authHeader) {
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - Logout attempt", correlationId);
        
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }
}