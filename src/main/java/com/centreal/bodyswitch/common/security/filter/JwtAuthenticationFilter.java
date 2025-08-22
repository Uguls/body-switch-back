package com.centreal.bodyswitch.common.security.filter;

import com.centreal.bodyswitch.common.response.CommonResponse;
import com.centreal.bodyswitch.common.security.jwt.JwtAuthenticationException;
import com.centreal.bodyswitch.common.security.jwt.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtTokenProvider tokenProvider;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
		FilterChain filterChain) throws ServletException, IOException {

		String requestURI = request.getRequestURI();
		String method = request.getMethod();
		String clientIp = getClientIpAddress(request);
		String userAgent = request.getHeader("User-Agent");
		String requestId = (String) request.getAttribute("requestId");
		if (requestId == null) {
			requestId = java.util.UUID.randomUUID().toString().substring(0, 8);
		}
		
		String token = resolveToken(request);
		
		log.debug("🔐 [AUTH] ID: {} | {} {} | IP: {} | Token: {}", 
				requestId, method, requestURI, clientIp, token != null ? "present" : "absent");

		if (token != null) {
			try {
				log.debug("🔐 [AUTH] ID: {} | Validating JWT token...", requestId);
				tokenProvider.validateToken(token);
				Authentication authentication = tokenProvider.getAuthentication(token);
				SecurityContextHolder.getContext().setAuthentication(authentication);
				
				String username = authentication.getName();
				log.info("🔐 [AUTH_SUCCESS] ID: {} | User: {} | {} {} | IP: {}", 
						requestId, username, method, requestURI, clientIp);
			} catch (JwtAuthenticationException e) {
				log.error("🔐 [AUTH_FAILED] ID: {} | {} {} | IP: {} | UA: {} | Error: {} | TokenHash: {}", 
						requestId, method, requestURI, clientIp, userAgent, e.getMessage(), 
						token != null ? Integer.toHexString(token.hashCode()) : "null");
				setErrorResponse(response, e);
				return;
			}
		} else {
			// 인증이 필요한 경로인지 확인
			if (isSecuredPath(requestURI)) {
				log.warn("🔐 [AUTH_MISSING] ID: {} | {} {} | IP: {} | UA: {} | No token provided for secured path", 
						requestId, method, requestURI, clientIp, userAgent);
			} else {
				log.debug("🔐 [AUTH_SKIP] ID: {} | {} {} | Public endpoint", requestId, method, requestURI);
			}
		}
		filterChain.doFilter(request, response);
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

	private boolean isSecuredPath(String uri) {
		// 공개 경로가 아닌 경우 보안 경로로 판단
		String[] publicPaths = {"/h2-console", "/swagger-ui", "/v3/api-docs", "/event", "/notice", "/inquiries", "/auth"};
		for (String path : publicPaths) {
			if (uri.startsWith(path)) {
				return false;
			}
		}
		return true;
	}

	private void setErrorResponse(HttpServletResponse response, JwtAuthenticationException e) throws IOException {
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType("application/json;charset=UTF-8");

		ObjectMapper objectMapper = new ObjectMapper();
		CommonResponse<?> errorResponse = CommonResponse.from(e.getResponseCode());
		response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
	}

	private String resolveToken(HttpServletRequest request) {
		String bearer = request.getHeader("Authorization");
		if (bearer != null && bearer.startsWith("Bearer ")) {
			return bearer.substring(7);
		}
		return null;
	}

}
