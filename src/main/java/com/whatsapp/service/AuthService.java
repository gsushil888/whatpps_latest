package com.whatsapp.service;

import com.whatsapp.dto.ApiResponse;
import com.whatsapp.dto.AuthRequest;
import com.whatsapp.dto.AuthResponse;
import com.whatsapp.entity.User;
import com.whatsapp.exception.AuthException;
import com.whatsapp.mapper.UserMapper;
import com.whatsapp.repository.UserRepository;
import com.whatsapp.util.AppConstants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final SessionService sessionService;
    private final OTPService otpService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    
    public ApiResponse<?> authenticate(AuthRequest request) {
        String correlationId = MDC.get("correlationId");
        try {
            return switch (determineLoginType(request)) {
                case PASSWORD -> handlePasswordLogin(request);
                case EMAIL -> handleEmailLogin(request);
                case MOBILE -> handleMobileLogin(request);
                case INVALID -> throw new AuthException(AppConstants.ERR_INVALID_CREDENTIALS, "Invalid login request");
            };
        } catch (UsernameNotFoundException e) {
            log.warn("Correlation ID: {} - User not found", correlationId);
            throw new AuthException(AppConstants.ERR_USER_NOT_FOUND, "User not found");
        } catch (Exception e) {
            log.error("Correlation ID: {} - Authentication error: {}", correlationId, e.getMessage(), e);
            throw new AuthException("AUTH_ERROR", "Authentication failed");
        }
    }
    
    private LoginType determineLoginType(AuthRequest request) {
        if (request.isPasswordLogin()) return LoginType.PASSWORD;
        if (request.isEmailLogin()) return LoginType.EMAIL;
        if (request.isMobileLogin()) return LoginType.MOBILE;
        return LoginType.INVALID;
    }
    
    private ApiResponse<AuthResponse> handlePasswordLogin(AuthRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new AuthException(AppConstants.ERR_USER_NOT_FOUND, "User not found"));
        
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new AuthException(AppConstants.ERR_INVALID_CREDENTIALS, "Invalid credentials");
        }
        
        var session = sessionService.createSession(user);
        var response = AuthResponse.forPasswordLogin(
                session.getAuthToken(), 
                sessionService.generateRefreshToken(user),
                userMapper.toDto(user)
        );
        
        return ApiResponse.success("Login successful", response);
    }
    
    private ApiResponse<AuthResponse> handleEmailLogin(AuthRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthException(AppConstants.ERR_USER_NOT_FOUND, "User not found"));
        
        String otp = otpService.generateOTP(user, "EMAIL", request.email());
        
        var response = AuthResponse.forOtpRequest(
                "OTP sent to your email", 
                maskEmail(request.email())
        );
        
        return ApiResponse.success(response);
    }
    
    private ApiResponse<AuthResponse> handleMobileLogin(AuthRequest request) {
        User user = userRepository.findByMobile(request.mobile())
                .orElseThrow(() -> new AuthException(AppConstants.ERR_USER_NOT_FOUND, "User not found"));
        
        String otp = otpService.generateOTP(user, "SMS", request.mobile());
        
        var response = AuthResponse.forOtpRequest(
                "OTP sent to your mobile", 
                maskMobile(request.mobile())
        );
        
        return ApiResponse.success(response);
    }
    
    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex > 2) {
            return email.substring(0, 2) + "***" + email.substring(atIndex);
        }
        return "***" + email.substring(atIndex);
    }
    
    private String maskMobile(String mobile) {
        if (mobile.length() > 4) {
            return "***" + mobile.substring(mobile.length() - 4);
        }
        return "***";
    }
    
    private enum LoginType {
        PASSWORD, EMAIL, MOBILE, INVALID
    }
}