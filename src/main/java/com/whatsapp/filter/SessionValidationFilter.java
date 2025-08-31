package com.whatsapp.filter;

import com.whatsapp.dto.ApiResponse;
import com.whatsapp.service.SessionService;
import com.whatsapp.util.AppConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;

@Component
@Order(3)
@Slf4j
@RequiredArgsConstructor
public class SessionValidationFilter implements Filter {
    
    private final SessionService sessionService;
    private final ObjectMapper objectMapper;
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI();
        
        // Skip session validation for authentication endpoints
        if (path.startsWith("/auth/login") || path.startsWith("/auth/register") || 
            path.startsWith("/auth/verify-otp") || path.startsWith("/auth/resend-otp")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String authHeader = httpRequest.getHeader(AppConstants.AUTH_HEADER);
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                if (sessionService.isValidSession(token)) {
                    sessionService.refreshSession(token);
                    filterChain.doFilter(request, response);
                } else {
                    sendErrorResponse(httpResponse, "Invalid or expired session", HttpStatus.UNAUTHORIZED);
                }
            } catch (Exception e) {
                log.error("Session validation error: {}", e.getMessage(), e);
                sendErrorResponse(httpResponse, "Session validation failed", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } else {
            sendErrorResponse(httpResponse, "Authorization header is missing", HttpStatus.UNAUTHORIZED);
        }
    }
    
    private void sendErrorResponse(HttpServletResponse response, String message, HttpStatus status) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        
        ApiResponse<?> apiResponse = ApiResponse.error(message);
        String jsonResponse = objectMapper.writeValueAsString(apiResponse);
        
        response.getWriter().write(jsonResponse);
    }
}