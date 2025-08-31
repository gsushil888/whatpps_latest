package com.whatsapp.service;

import com.whatsapp.entity.ErrorLog;
import com.whatsapp.repository.ErrorLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ErrorLogService {
    
    private final ErrorLogRepository errorLogRepository;
    
    @Async
    public void logError(ErrorLog errorLog) {
        try {
            errorLogRepository.save(errorLog);
            log.info("Error logged with correlation ID: {}", errorLog.getCorrelationId());
        } catch (Exception e) {
            log.error("Failed to save error log: {}", e.getMessage(), e);
        }
    }
}