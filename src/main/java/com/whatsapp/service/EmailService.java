package com.whatsapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;


@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    
    @Value("${app.email.from}")
    private String fromEmail;
    
    @Value("${app.name}")
    private String appName;
    
    @Value("${app.otp.ttl:5m}")
    private String otpTtl;
    
    @Async
    public void sendOTPEmail(String to, String username, String otpCode) {
        String correlationId = MDC.get("correlationId");
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Your OTP Code for " + appName);
            
            Context context = new Context();
            context.setVariable("appName", appName);
            context.setVariable("username", username);
            context.setVariable("otp", otpCode);
            
            int expiryMinutes = Integer.parseInt(otpTtl.replaceAll("[^0-9]", ""));
            context.setVariable("expiryMinutes", expiryMinutes);
            
            String htmlContent = templateEngine.process("otp-email-template", context);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Correlation ID: {} - OTP email sent to {}", correlationId, to);
        } catch (Exception e) {
            log.error("Correlation ID: {} - Failed to send OTP email to {}: {}", 
                     correlationId, to, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }
}