package com.whatsapp.filter;

import com.whatsapp.util.AppConstants;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(2)
public class DeviceCaptureFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        String deviceId = httpRequest.getHeader(AppConstants.DEVICE_ID_HEADER);
        String deviceType = httpRequest.getHeader(AppConstants.DEVICE_TYPE_HEADER);
        String userAgent = httpRequest.getHeader("User-Agent");
        String ipAddress = getClientIp(httpRequest);
        
        if (deviceId == null) {
            deviceId = UUID.randomUUID().toString();
        }
        
        DeviceContextHolder.setDeviceId(deviceId);
        DeviceContextHolder.setDeviceType(deviceType);
        DeviceContextHolder.setUserAgent(userAgent);
        DeviceContextHolder.setIpAddress(ipAddress);
        
        try {
            chain.doFilter(request, response);
        } finally {
            DeviceContextHolder.clear();
        }
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
    
    public static class DeviceContextHolder {
        private static final ThreadLocal<String> deviceId = new ThreadLocal<>();
        private static final ThreadLocal<String> deviceType = new ThreadLocal<>();
        private static final ThreadLocal<String> userAgent = new ThreadLocal<>();
        private static final ThreadLocal<String> ipAddress = new ThreadLocal<>();
        
        public static void setDeviceId(String id) { deviceId.set(id); }
        public static String getDeviceId() { return deviceId.get(); }
        
        public static void setDeviceType(String type) { deviceType.set(type); }
        public static String getDeviceType() { return deviceType.get(); }
        
        public static void setUserAgent(String agent) { userAgent.set(agent); }
        public static String getUserAgent() { return userAgent.get(); }
        
        public static void setIpAddress(String ip) { ipAddress.set(ip); }
        public static String getIpAddress() { return ipAddress.get(); }
        
        public static void clear() {
            deviceId.remove();
            deviceType.remove();
            userAgent.remove();
            ipAddress.remove();
        }
    }
}