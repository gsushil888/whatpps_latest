package com.whatsapp.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "error_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String correlationId;
    
    @Column(nullable = false)
    private String errorCode;
    
    @Column(length = 1000, nullable = false)
    private String errorMessage;
    
    private String httpMethod;
    
    private String ipAddress;
    
    private String requestPath;
    
    @Lob
    private String stackTrace;
    
    private String userAgent;
    
    private Long userId;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
}