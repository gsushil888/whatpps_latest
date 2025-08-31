package com.whatsapp.service;

import com.whatsapp.entity.Session;
import com.whatsapp.entity.User;
import com.whatsapp.filter.DeviceCaptureFilter;
import com.whatsapp.repository.SessionRepository;
import com.whatsapp.util.AppConstants;
import com.whatsapp.util.JwtTokenUtil;
import com.whatsapp.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SessionService {
    
    private final SessionRepository sessionRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final RedisUtil redisUtil;
    
    @Value("${app.redis.enabled:true}")
    private boolean redisEnabled;
    
    @Value("${jwt.refresh-token-validity:86400000}")
    private long refreshTokenValidity;
    
    public Session createSession(User user) {
        String deviceId = DeviceCaptureFilter.DeviceContextHolder.getDeviceId();
        invalidateExistingSessions(user.getId(), deviceId);
        
        Session session = new Session();
        session.setUser(user);
        session.setDeviceId(deviceId);
        session.setDeviceType(DeviceCaptureFilter.DeviceContextHolder.getDeviceType());
        session.setUserAgent(DeviceCaptureFilter.DeviceContextHolder.getUserAgent());
        session.setIpAddress(DeviceCaptureFilter.DeviceContextHolder.getIpAddress());
        
        String token = jwtTokenUtil.generateToken(user);
        session.setAuthToken(token);
        
        Session savedSession = sessionRepository.save(session);
        
        if (redisEnabled) {
            redisUtil.setValue(AppConstants.SESSION_CACHE_PREFIX + token, savedSession, 
                    Duration.ofMinutes(20));
        }
        
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - Created session for user: {}", correlationId, user.getId());
        
        return savedSession;
    }
    
    public boolean isValidSession(String token) {
        if (redisEnabled) {
            Session cachedSession = (Session) redisUtil.getValue(AppConstants.SESSION_CACHE_PREFIX + token);
            if (cachedSession != null) {
                return !cachedSession.getExpiresAt().isBefore(LocalDateTime.now());
            }
        }
        
        Optional<Session> sessionOpt = sessionRepository.findByAuthToken(token);
        if (sessionOpt.isPresent()) {
            Session session = sessionOpt.get();
            boolean isValid = !session.getExpiresAt().isBefore(LocalDateTime.now());
            
            if (isValid && redisEnabled) {
                redisUtil.setValue(AppConstants.SESSION_CACHE_PREFIX + token, session, 
                        Duration.between(LocalDateTime.now(), session.getExpiresAt()));
            }
            
            return isValid;
        }
        
        return false;
    }
    
    public void refreshSession(String token) {
        Optional<Session> sessionOpt = sessionRepository.findByAuthToken(token);
        if (sessionOpt.isPresent()) {
            Session session = sessionOpt.get();
            session.setLastActivityAt(LocalDateTime.now());
            session.setExpiresAt(LocalDateTime.now().plusMinutes(20));
            
            sessionRepository.save(session);
            
            if (redisEnabled) {
                redisUtil.setValue(AppConstants.SESSION_CACHE_PREFIX + token, session, 
                        Duration.ofMinutes(20));
            }
        }
    }
    
    public String generateRefreshToken(User user) {
        return jwtTokenUtil.generateRefreshToken(user);
    }
    
    private void invalidateExistingSessions(Long userId, String deviceId) {
        List<Session> existingSessions = sessionRepository
                .findByUserIdAndDeviceIdAndExpiresAtAfter(
                        userId, deviceId, LocalDateTime.now());
        
        for (Session session : existingSessions) {
            session.setExpiresAt(LocalDateTime.now());
            sessionRepository.save(session);
            
            if (redisEnabled) {
                redisUtil.deleteValue(AppConstants.SESSION_CACHE_PREFIX + session.getAuthToken());
            }
        }
    }
    
    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void cleanupExpiredSessions() {
        sessionRepository.deleteExpiredSessions(LocalDateTime.now());
        log.info("Cleaned up expired sessions");
    }
}