package com.whatsapp.util;

public class AppConstants {
    // Security
    public static final String[] WHITELISTED_URLS = {
            "/auth/login",
            "/auth/verify-otp",
            "/auth/refresh-token",
            "/auth/resend-otp",
            "/error",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**"
    };
    
    // Headers
    public static final String AUTH_HEADER = "Authorization";
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String DEVICE_ID_HEADER = "X-Device-ID";
    public static final String DEVICE_TYPE_HEADER = "X-Device-Type";
    
    // Cache keys
    public static final String SESSION_CACHE_PREFIX = "session:";
    public static final String OTP_CACHE_PREFIX = "otp:";
    
    // Error codes
    public static final String ERR_INVALID_CREDENTIALS = "AUTH_001";
    public static final String ERR_SESSION_EXPIRED = "AUTH_002";
    public static final String ERR_OTP_EXPIRED = "AUTH_003";
    public static final String ERR_OTP_INVALID = "AUTH_004";
    public static final String ERR_USER_NOT_FOUND = "AUTH_005";
    public static final String ERR_USERNAME_EXISTS = "AUTH_006";
    
    private AppConstants() {
        // Utility class
    }
}