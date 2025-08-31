package com.whatsapp.exception;

import com.whatsapp.dto.ApiResponse;
import com.whatsapp.entity.ErrorLog;
import com.whatsapp.service.ErrorLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.io.PrintWriter;
import java.io.StringWriter;

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

	private final ErrorLogService errorLogService;

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleException(Exception ex, WebRequest request) {
		String correlationId = MDC.get("correlationId");
		HttpServletRequest httpRequest = ((ServletWebRequest) request).getRequest();

		var errorLog = createErrorLog(ex, httpRequest, correlationId, "INTERNAL_ERROR");
		errorLogService.logError(errorLog);

		log.error("Correlation ID: {} - Error: {}", correlationId, ex.getMessage(), ex);

		var response = ApiResponse.error("An unexpected error occurred. Reference ID: " + correlationId);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	}

	@ExceptionHandler(AuthException.class)
	public ResponseEntity<ApiResponse<Void>> handleAuthException(AuthException ex, WebRequest request) {
		String correlationId = MDC.get("correlationId");
		HttpServletRequest httpRequest = ((ServletWebRequest) request).getRequest();

		var errorLog = createErrorLog(ex, httpRequest, correlationId, ex.getErrorCode());
		errorLogService.logError(errorLog);

		log.warn("Correlation ID: {} - Auth Error: {}", correlationId, ex.getMessage());

		var response = ApiResponse.error(ex.getMessage());
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
	}

	@ExceptionHandler(OTPException.class)
	public ResponseEntity<ApiResponse<Void>> handleOTPException(OTPException ex, WebRequest request) {
		String correlationId = MDC.get("correlationId");
		HttpServletRequest httpRequest = ((ServletWebRequest) request).getRequest();

		var errorLog = createErrorLog(ex, httpRequest, correlationId, ex.getErrorCode());
		errorLogService.logError(errorLog);

		log.warn("Correlation ID: {} - OTP Error: {}", correlationId, ex.getMessage());

		var response = ApiResponse.error(ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	private ErrorLog createErrorLog(Exception ex, HttpServletRequest httpRequest, String correlationId,
			String errorCode) {
		var errorLog = new ErrorLog();
		errorLog.setCorrelationId(correlationId);
		errorLog.setErrorCode(errorCode);
		errorLog.setErrorMessage(ex.getMessage());
		errorLog.setHttpMethod(httpRequest.getMethod());
		errorLog.setIpAddress(httpRequest.getRemoteAddr());
		errorLog.setRequestPath(httpRequest.getRequestURI());
		errorLog.setStackTrace(getStackTraceAsString(ex));
		errorLog.setUserAgent(httpRequest.getHeader("User-Agent"));

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication
				.getPrincipal() instanceof com.whatsapp.service.CustomUserDetailsService.UserPrincipal userPrincipal) {
			errorLog.setUserId(userPrincipal.getId());
		}

		return errorLog;
	}

	private String getStackTraceAsString(Exception ex) {
		var sw = new StringWriter();
		var pw = new PrintWriter(sw);
		ex.printStackTrace(pw);
		return sw.toString();
	}
}