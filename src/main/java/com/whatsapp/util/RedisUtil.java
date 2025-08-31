package com.whatsapp.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@Slf4j
@RequiredArgsConstructor
public class RedisUtil {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Value("${app.redis.enabled:true}")
    private boolean redisEnabled;
    
    public void setValue(String key, Object value, Duration ttl) {
        if (!redisEnabled) return;
        
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
        } catch (Exception e) {
            log.error("Redis set operation failed: {}", e.getMessage());
        }
    }
    
    public Object getValue(String key) {
        if (!redisEnabled) return null;
        
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis get operation failed: {}", e.getMessage());
            return null;
        }
    }
    
    public void deleteValue(String key) {
        if (!redisEnabled) return;
        
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("Redis delete operation failed: {}", e.getMessage());
        }
    }
    
    public boolean isEnabled() {
        return redisEnabled;
    }
}