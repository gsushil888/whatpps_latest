package com.whatsapp.service;

import com.whatsapp.dto.ProfileUpdateRequest;
import com.whatsapp.dto.UserDto;
import com.whatsapp.entity.User;
import com.whatsapp.exception.AuthException;
import com.whatsapp.mapper.UserMapper;
import com.whatsapp.repository.UserRepository;
import com.whatsapp.util.AppConstants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    
    @Transactional
    public UserDto updateUserProfile(ProfileUpdateRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String correlationId = MDC.get("correlationId");
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        if (request.profileImage() != null) {
            user.setProfileImage(request.profileImage());
        }
        
        if (request.status() != null) {
            user.setStatus(request.status());
        }
        
        if (request.notificationsEnabled() != null) {
            user.setNotificationsEnabled(request.notificationsEnabled());
        }
        
        if (request.username() != null && !request.username().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.username())) {
                throw new AuthException(AppConstants.ERR_USERNAME_EXISTS, "Username already exists");
            }
            user.setUsername(request.username());
        }
        
        User updatedUser = userRepository.save(user);
        log.info("Correlation ID: {} - Updated profile for user: {}", correlationId, username);
        
        return userMapper.toDto(updatedUser);
    }
    
    public UserDto getCurrentUserProfile() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        return userMapper.toDto(user);
    }
}