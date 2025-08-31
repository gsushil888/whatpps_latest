package com.whatsapp.exception;

import lombok.Getter;

@Getter
public class OTPException extends RuntimeException {
    private final String errorCode;
    
    public OTPException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}