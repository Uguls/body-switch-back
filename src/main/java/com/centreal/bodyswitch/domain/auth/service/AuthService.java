package com.centreal.bodyswitch.domain.auth.service;

import com.centreal.bodyswitch.common.security.CustomUserDetails;
import com.centreal.bodyswitch.common.security.jwt.JwtTokenProvider;
import com.centreal.bodyswitch.common.service.TokenBlacklistService;
import com.centreal.bodyswitch.domain.admin.constants.AdminExceptionCode;
import com.centreal.bodyswitch.domain.admin.entity.Admin;
import com.centreal.bodyswitch.domain.admin.exception.AdminException;
import com.centreal.bodyswitch.domain.admin.repository.AdminRepository;
import com.centreal.bodyswitch.domain.auth.constants.AuthExceptionCode;
import com.centreal.bodyswitch.domain.auth.dto.request.LoginRequest;
import com.centreal.bodyswitch.domain.auth.dto.request.SignupRequest;
import com.centreal.bodyswitch.domain.auth.dto.response.LoginResponse;
import com.centreal.bodyswitch.domain.auth.dto.response.SignupResponse;
import com.centreal.bodyswitch.domain.auth.exception.AuthException;
import com.centreal.bodyswitch.common.audit.AuditLogService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminRepository adminRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;
    private final AuditLogService auditLogService;

    @Getter
    @AllArgsConstructor
    public static class LoginResult {
        private final LoginResponse loginResponse;
        private final String refreshToken;
    }

    public LoginResult login(LoginRequest request) {
        UsernamePasswordAuthenticationToken authenticationToken = 
            new UsernamePasswordAuthenticationToken(request.getLoginId(), request.getPassword());

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        String accessToken = jwtTokenProvider.createAccessToken(authentication);
        String refreshToken = jwtTokenProvider.createRefreshToken(authentication);
        
        Admin admin = adminRepository.findByLoginId(request.getLoginId())
                .orElseThrow(() -> new AuthException(AuthExceptionCode.USER_NOT_FOUND));

        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken(accessToken)
                .loginId(admin.getLoginId())
                .username(admin.getUsername())
                .build();

        // 로그인 감사 로그 기록
        CustomUserDetails userDetails = new CustomUserDetails(admin);
        auditLogService.logLoginAction(userDetails);

        return new LoginResult(loginResponse, refreshToken);
    }

    public LoginResult refreshToken(String refreshToken) {
        jwtTokenProvider.validateToken(refreshToken);
        
        String tokenId = jwtTokenProvider.getTokenId(refreshToken);
        if (tokenBlacklistService.isTokenBlacklisted(tokenId)) {
            throw new AuthException(AuthExceptionCode.INVALID_TOKEN);
        }
        
        Authentication authentication = jwtTokenProvider.getAuthentication(refreshToken);
        
        tokenBlacklistService.blacklistToken(tokenId);
        
        String newAccessToken = jwtTokenProvider.createAccessToken(authentication);
        String newRefreshToken = jwtTokenProvider.createRefreshToken(authentication);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Admin admin = userDetails.getAdmin();

        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken(newAccessToken)
                .loginId(admin.getLoginId())
                .username(admin.getUsername())
                .build();
        
        return new LoginResult(loginResponse, newRefreshToken);
    }

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        if (adminRepository.findByLoginId(request.getLoginId()).isPresent()) {
            throw new AuthException(AuthExceptionCode.USERNAME_ALREADY_EXISTS);
        }
        
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        
        Admin admin = Admin.builder()
                .loginId(request.getLoginId())
                .username(request.getUsername())
                .password(encodedPassword)
                .build();
        
        Admin savedAdmin = adminRepository.save(admin);
        
        return SignupResponse.builder()
                .message("회원가입이 성공적으로 완료되었습니다.")
                .loginId(savedAdmin.getLoginId())
                .username(savedAdmin.getUsername())
                .build();
    }

    public void logout(String refreshToken) {
        if (refreshToken != null) {
            String tokenId = jwtTokenProvider.getTokenId(refreshToken);
            if (tokenId != null) {
                tokenBlacklistService.blacklistToken(tokenId);
            }
        }
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            SecurityContextHolder.getContext().setAuthentication(null);
            SecurityContextHolder.clearContext();
        }
    }

}
