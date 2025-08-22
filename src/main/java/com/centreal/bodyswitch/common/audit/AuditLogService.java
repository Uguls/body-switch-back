package com.centreal.bodyswitch.common.audit;

import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private static final String AUDIT_LOGGER_NAME = "AUDIT";
    private static final org.slf4j.Logger auditLogger = org.slf4j.LoggerFactory.getLogger(AUDIT_LOGGER_NAME);
    
    private final ObjectMapper objectMapper;

    public void logAction(AuditAction action, String entityType, String entityId, 
                         CustomUserDetails user, String details) {
        try {
            String ipAddress = getClientIpAddress();
            LocalDateTime timestamp = LocalDateTime.now();
            
            // 구조화된 감사 로그 생성
            AuditLogEntry logEntry = AuditLogEntry.builder()
                    .timestamp(timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .action(action.name())
                    .actionDescription(action.getDescription())
                    .entityType(entityType)
                    .entityId(entityId)
                    .adminId(user.getUsername())
                    .adminName(user.getUsername())
                    .details(details)
                    .ipAddress(ipAddress)
                    .build();
            
            // JSON 형태로 감사 로그 파일에 기록
            String jsonLog = objectMapper.writeValueAsString(logEntry);
            auditLogger.info(jsonLog);
            
            log.debug("감사 로그 기록: action={}, entityType={}, entityId={}, admin={}, ip={}", 
                    action, entityType, entityId, user.getUsername(), ipAddress);
                    
        } catch (Exception e) {
            log.error("감사 로그 기록 실패: action={}, entityType={}, entityId={}", 
                    action, entityType, entityId, e);
        }
    }

    public void logLoginAction(CustomUserDetails user) {
        logAction(AuditAction.ADMIN_LOGIN, "ADMIN", user.getUsername(), user, 
                "관리자 로그인: " + user.getUsername());
    }

    public void logLogoutAction(CustomUserDetails user) {
        logAction(AuditAction.ADMIN_LOGOUT, "ADMIN", user.getUsername(), user, 
                "관리자 로그아웃: " + user.getUsername());
    }

    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = 
                    (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();
            
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            
            String xRealIp = request.getHeader("X-Real-IP");
            if (xRealIp != null && !xRealIp.isEmpty()) {
                return xRealIp;
            }
            
            return request.getRemoteAddr();
        } catch (Exception e) {
            log.warn("IP 주소 추출 실패: {}", e.getMessage());
            return "unknown";
        }
    }
}