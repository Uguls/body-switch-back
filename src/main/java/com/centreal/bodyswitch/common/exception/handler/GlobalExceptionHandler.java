package com.centreal.bodyswitch.common.exception.handler;

import com.centreal.bodyswitch.common.exception.BaseException;
import com.centreal.bodyswitch.common.exception.dto.ValidationError;
import com.centreal.bodyswitch.common.response.CommonResponse;
import com.centreal.bodyswitch.common.response.CommonResponses;
import com.centreal.bodyswitch.common.response.ResponseCode;
import com.centreal.bodyswitch.domain.admin.constants.AdminExceptionCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(BaseException.class)
	public ResponseEntity<CommonResponse<ResponseCode>> handleBaseException(BaseException baseException, HttpServletRequest request) {
		String requestId = (String) request.getAttribute("requestId");
		String method = request.getMethod();
		String uri = request.getRequestURI();
		String clientIp = getClientIpAddress(request);
		String userAgent = request.getHeader("User-Agent");
		String username = getCurrentUsername();
		
		log.error("🚨 [BUSINESS_ERROR] ID: {} | User: {} | {} {} | IP: {} | UA: {} | Error: {} | Code: {}", 
				requestId, username, method, uri, clientIp, userAgent, 
				baseException.getMessage(), baseException.getResponseCode().getCode());

		return ResponseEntity.status(baseException.getHttpStatus())
			.body(CommonResponse.from(baseException.getResponseCode()));
	}

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<CommonResponse<?>> handleBadCredentialsException(BadCredentialsException badCredentialsException, HttpServletRequest request) {
		String requestId = (String) request.getAttribute("requestId");
		String method = request.getMethod();
		String uri = request.getRequestURI();
		String clientIp = getClientIpAddress(request);
		String userAgent = request.getHeader("User-Agent");
		
		log.error("🚨 [AUTH_ERROR] ID: {} | {} {} | IP: {} | UA: {} | Error: Invalid credentials", 
				requestId, method, uri, clientIp, userAgent);
				
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(CommonResponse.from(AdminExceptionCode.INVALID_CREDENTIALS));
    }

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<CommonResponses<ValidationError>> inputValidationExceptionHandler(MethodArgumentNotValidException ex, HttpServletRequest request) {
		BindingResult result = ex.getBindingResult();
		String requestId = (String) request.getAttribute("requestId");
		String method = request.getMethod();
		String uri = request.getRequestURI();
		String clientIp = getClientIpAddress(request);
		String username = getCurrentUsername();
		
		log.error("🚨 [VALIDATION_ERROR] ID: {} | User: {} | {} {} | IP: {} | Errors: {}", 
				requestId, username, method, uri, clientIp, result.getFieldErrors().toString());

		List<ValidationError> validationErrors = result.getFieldErrors()
			.stream()
			.map(fieldError -> ValidationError.builder()
				.field(fieldError.getField())
				.message(fieldError.getDefaultMessage())
				.code(fieldError.getCode())
				.build())
			.toList();

		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(CommonResponses.of(HttpStatus.BAD_REQUEST.name(), "잘못된 요청입니다.", validationErrors));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<CommonResponse<Void>> handleUnexpectedException(Exception ex, HttpServletRequest request) {
		String requestId = (String) request.getAttribute("requestId");
		String method = request.getMethod();
		String uri = request.getRequestURI();
		String clientIp = getClientIpAddress(request);
		String userAgent = request.getHeader("User-Agent");
		String username = getCurrentUsername();
		
		log.error("🚨 [SYSTEM_ERROR] ID: {} | User: {} | {} {} | IP: {} | UA: {} | Error: {} | StackTrace: ", 
				requestId, username, method, uri, clientIp, userAgent, ex.getMessage(), ex);

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(CommonResponse.of("INTERNAL_SERVER_ERROR", "시스템 오류가 발생했습니다."));
	}

	private String getClientIpAddress(HttpServletRequest request) {
		String xForwardedFor = request.getHeader("X-Forwarded-For");
		if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
			return xForwardedFor.split(",")[0].trim();
		}
		String xRealIP = request.getHeader("X-Real-IP");
		if (xRealIP != null && !xRealIP.isEmpty()) {
			return xRealIP;
		}
		return request.getRemoteAddr();
	}

	private String getCurrentUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
			return authentication.getName();
		}
		return "anonymous";
	}
}
