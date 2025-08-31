package com.whatsapp.service;

import com.whatsapp.entity.OTP;
import com.whatsapp.entity.User;
import com.whatsapp.repository.OTPRepository;
import com.whatsapp.util.AppConstants;
import com.whatsapp.util.DurationUtil;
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
import java.util.Random;

@Service
@Slf4j
@RequiredArgsConstructor
public class OTPService {
    
    private final OTPRepository otpRepository;
    private final EmailService emailService;
    private final RedisUtil redisUtil;
    
    @Value("${app.otp.ttl:5m}")
    private String otpTtl;
    
    @Value("${app.otp.redis-enabled:true}")
    private boolean redisEnabled;
    
    @Value("${app.otp.length:6}")
    private int otpLength;
    
    public String generateOTP(User user, String type, String destination) {
        String correlationId = MDC.get("correlationId");
        log.info("Correlation ID: {} - Generating OTP for user: {}", correlationId, user.getId());
        
        invalidateExistingOTPs(user.getId(), destination);
        
        String otpCode = generateRandomOTP();
        
        OTP otp = new OTP();
        otp.setUser(user);
        otp.setCode(otpCode);
        otp.setDestination(destination);
        otp.setType(type);
        
        OTP savedOTP = otpRepository.save(otp);
        
        String cacheKey = AppConstants.OTP_CACHE_PREFIX + destination;
        if (redisEnabled) {
            Duration ttl = DurationUtil.parseDuration(otpTtl);
            redisUtil.setValue(cacheKey, savedOTP, ttl);
        }
        
        if ("EMAIL".equalsIgnoreCase(type)) {
            emailService.sendOTPEmail(destination, user.getUsername(), otpCode);
        } else if ("SMS".equalsIgnoreCase(type)) {
            log.info("Correlation ID: {} - SMS OTP {} sent to {}", correlationId, otpCode, destination);
        }
        
        return otpCode;
    }
    
    public boolean verifyOTP(String destination, String code) {
        String cacheKey = AppConstants.OTP_CACHE_PREFIX + destination;
        if (redisEnabled) {
            OTP cachedOTP = (OTP) redisUtil.getValue(cacheKey);
            if (cachedOTP != null) {
                boolean isValid = code.equals(cachedOTP.getCode()) && 
                        !cachedOTP.getExpiresAt().isBefore(LocalDateTime.now());
                
                if (isValid) {
                    markOTPAsUsed(cachedOTP);
                    redisUtil.deleteValue(cacheKey);
                }
                
                return isValid;
            }
        }
        
        Optional<OTP> otpOpt = otpRepository.findByDestinationAndCodeAndUsedFalse(destination, code);
        if (otpOpt.isPresent()) {
            OTP otp = otpOpt.get();
            boolean isValid = !otp.getExpiresAt().isBefore(LocalDateTime.now());
            
            if (isValid) {
                markOTPAsUsed(otp);
                
                if (redisEnabled) {
                    redisUtil.setValue(cacheKey, otp, 
                            Duration.between(LocalDateTime.now(), otp.getExpiresAt()));
                }
            }
            
            return isValid;
        }
        
        return false;
    }
    
    private void invalidateExistingOTPs(Long userId, String destination) {
        List<OTP> existingOTPs = otpRepository.findByUserIdAndDestinationAndUsedFalse(
                userId, destination);
        
        for (OTP otp : existingOTPs) {
            otp.setUsed(true);
            otpRepository.save(otp);
            
            String cacheKey = AppConstants.OTP_CACHE_PREFIX + destination;
            if (redisEnabled) {
                redisUtil.deleteValue(cacheKey);
            }
        }
    }
    
    private void markOTPAsUsed(OTP otp) {
        otp.setUsed(true);
        otpRepository.save(otp);
    }
    
    private String generateRandomOTP() {
        Random random = new Random();
        StringBuilder otp = new StringBuilder();
        
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        
        return otp.toString();
    }
    
    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void cleanupExpiredOtps() {
        otpRepository.deleteExpiredOtps();
        log.info("Cleaned up expired OTPs");
    }
}