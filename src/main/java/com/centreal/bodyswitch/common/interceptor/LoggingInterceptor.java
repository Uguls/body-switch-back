package com.centreal.bodyswitch.common.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.util.UUID;
import org.slf4j.MDC;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoggingInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 요청 ID 생성 (추적용)
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        request.setAttribute("requestId", requestId);
        request.setAttribute("startTime", System.currentTimeMillis());
        
        // MDC에 requestId 추가 (로그 패턴에서 사용)
        MDC.put("requestId", requestId);
        
        // 요청 정보 로깅
        logRequest(request, requestId);
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        try {
            String requestId = (String) request.getAttribute("requestId");
            Long startTime = (Long) request.getAttribute("startTime");
            long duration = System.currentTimeMillis() - startTime;
            
            // 응답 정보 로깅
            logResponse(request, response, requestId, duration, ex);
        } finally {
            // MDC 정리 (메모리 누수 방지)
            MDC.clear();
        }
    }
    
    private void logRequest(HttpServletRequest request, String requestId) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String userAgent = request.getHeader("User-Agent");
        String clientIp = getClientIpAddress(request);
        
        // 인증 정보
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.isAuthenticated()) ? auth.getName() : "anonymous";
        
        log.info("🔵 [REQUEST] ID: {} | {} {} | User: {} | IP: {} | UA: {}", 
                requestId, method, uri, username, clientIp, userAgent);
        
        // 쿼리 파라미터 로깅
        if (request.getQueryString() != null) {
            log.debug("📋 [PARAMS] ID: {} | Query: {}", requestId, request.getQueryString());
        }
        
        // Request Body 로깅 (POST, PUT, PATCH)
        if (request instanceof ContentCachingRequestWrapper && 
            ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method))) {
            logRequestBody(request, requestId);
        }
    }
    
    private void logResponse(HttpServletRequest request, HttpServletResponse response, 
                           String requestId, long duration, Exception ex) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        int status = response.getStatus();
        
        if (ex != null) {
            log.error("🔴 [ERROR] ID: {} | {} {} | Status: {} | Duration: {}ms | Error: {}", 
                    requestId, method, uri, status, duration, ex.getMessage());
        } else if (status >= 400) {
            log.warn("🟡 [RESPONSE] ID: {} | {} {} | Status: {} | Duration: {}ms", 
                    requestId, method, uri, status, duration);
        } else {
            log.info("🟢 [RESPONSE] ID: {} | {} {} | Status: {} | Duration: {}ms", 
                    requestId, method, uri, status, duration);
        }
        
        // Response Body 로깅 (에러 응답일 때)
        if (response instanceof ContentCachingResponseWrapper && status >= 400) {
            logResponseBody(response, requestId);
        }
    }
    
    private void logRequestBody(HttpServletRequest request, String requestId) {
        try {
            ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
            byte[] content = wrapper.getContentAsByteArray();
            if (content.length > 0) {
                String body = new String(content, wrapper.getCharacterEncoding());
                // 비밀번호 등 민감정보 마스킹
                String maskedBody = maskSensitiveData(body);
                log.debug("📤 [REQ_BODY] ID: {} | {}", requestId, maskedBody);
            }
        } catch (Exception e) {
            log.debug("📤 [REQ_BODY] ID: {} | Failed to log request body: {}", requestId, e.getMessage());
        }
    }
    
    private void logResponseBody(HttpServletResponse response, String requestId) {
        try {
            ContentCachingResponseWrapper wrapper = (ContentCachingResponseWrapper) response;
            byte[] content = wrapper.getContentAsByteArray();
            if (content.length > 0) {
                String body = new String(content, wrapper.getCharacterEncoding());
                log.debug("📥 [RES_BODY] ID: {} | {}", requestId, body);
            }
        } catch (Exception e) {
            log.debug("📥 [RES_BODY] ID: {} | Failed to log response body: {}", requestId, e.getMessage());
        }
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
            "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", 
            "WL-Proxy-Client-IP", "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", 
            "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", 
            "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"
        };
        
        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
    
    private String maskSensitiveData(String body) {
        // 민감정보 마스킹 (비밀번호, 토큰 등)
        return body.replaceAll("(\"password\"\\s*:\\s*\")[^\"]*\"", "$1***\"")
                  .replaceAll("(\"token\"\\s*:\\s*\")[^\"]*\"", "$1***\"")
                  .replaceAll("(\"refreshToken\"\\s*:\\s*\")[^\"]*\"", "$1***\"");
    }
}