package com.centreal.bodyswitch.common.security.jwt;

import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.centreal.bodyswitch.common.security.CustomUserDetailsService;
import com.centreal.bodyswitch.common.service.TokenBlacklistService;
import com.centreal.bodyswitch.domain.admin.repository.AdminRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

	private final AdminRepository adminRepository;
	private final CustomUserDetailsService customUserDetailsService;
	private final TokenBlacklistService tokenBlacklistService;

	private static final String AUTHORIZATION_HEADER = "Authorization";
	private static final String BEARER_PREFIX = "Bearer ";
	private static final String ROLES_KEY = "roles";

	@Value("${jwt.secret}")
	private String secret;
	@Value("${jwt.accessToken-expiration-time}")
	private long accessTokenExpirationTime;
	@Value("${jwt.refreshToken-expiration-time}")
	private long refreshTokenExpirationTime;
	private SecretKey secretKey;

	@PostConstruct
	protected void init() {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
	}

	public String createAccessToken(Authentication authentication) {
		CustomUserDetails userDetails = (CustomUserDetails)authentication.getPrincipal();
		String loginId = userDetails.getUsername();

		String authorities = authentication.getAuthorities().stream()
			.map(GrantedAuthority::getAuthority)
			.collect(Collectors.joining(","));

		long now = (new Date()).getTime();
		Date validity = new Date(now + this.accessTokenExpirationTime);

		return Jwts.builder()
			.subject(loginId)
			.claim(ROLES_KEY, authorities)
			.claim("username", userDetails.getAdmin().getUsername()) // 실제 사용자명
			.issuedAt(new Date())
			.expiration(validity)
			.signWith(secretKey, Jwts.SIG.HS512)
			.compact();
	}

	public String createRefreshToken(Authentication authentication) {
		CustomUserDetails userDetails = (CustomUserDetails)authentication.getPrincipal();
		String loginId = userDetails.getUsername();

		long now = (new Date()).getTime();
		Date validity = new Date(now + this.refreshTokenExpirationTime);
		String jti = java.util.UUID.randomUUID().toString();

		return Jwts.builder()
			.subject(loginId)
			.id(jti)
			.issuedAt(new Date())
			.expiration(validity)
			.signWith(secretKey, Jwts.SIG.HS512)
			.compact();
	}

	public void validateToken(String token) throws JwtAuthenticationException {
		try {
			JwtParser parser = Jwts.parser().verifyWith(secretKey).build();
			Jws<Claims> claims = parser.parseClaimsJws(token);
			
			String tokenId = claims.getBody().getId();
			if (tokenId != null && tokenBlacklistService.isTokenBlacklisted(tokenId)) {
				throw new JwtAuthenticationException(JwtExceptionCode.BLACKLISTED_TOKEN);
			}
		} catch (SecurityException | MalformedJwtException e) {
			throw new JwtAuthenticationException(JwtExceptionCode.INVALID_SIGNATURE);
		} catch (ExpiredJwtException e) {
			throw new JwtAuthenticationException(JwtExceptionCode.EXPIRED_TOKEN);
		} catch (UnsupportedJwtException e) {
			throw new JwtAuthenticationException(JwtExceptionCode.UNSUPPORTED_TOKEN);
		} catch (IllegalArgumentException e) {
			throw new JwtAuthenticationException(JwtExceptionCode.INVALID_TOKEN);
		}
	}

	public Authentication getAuthentication(String token) {
		JwtParser parser = Jwts.parser()
			.verifyWith(secretKey)
			.build();

		Jws<Claims> claims = parser.parseSignedClaims(token);
		String loginId = claims.getBody().getSubject();

		UserDetails userDetails = customUserDetailsService.loadUserByUsername(loginId);

		return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
	}

	public String getTokenId(String token) {
		try {
			JwtParser parser = Jwts.parser()
				.verifyWith(secretKey)
				.build();

			Jws<Claims> claims = parser.parseSignedClaims(token);
			return claims.getBody().getId();
		} catch (Exception e) {
			return null;
		}
	}

}
