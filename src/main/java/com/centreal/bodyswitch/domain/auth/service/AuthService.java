package com.centreal.bodyswitch.domain.auth.service;

import com.centreal.bodyswitch.common.security.jwt.JwtTokenProvider;
import com.centreal.bodyswitch.domain.admin.constants.AdminExceptionCode;
import com.centreal.bodyswitch.domain.admin.entity.Admin;
import com.centreal.bodyswitch.domain.admin.exception.AdminException;
import com.centreal.bodyswitch.domain.admin.repository.AdminRepository;
import com.centreal.bodyswitch.domain.auth.dto.request.LoginRequest;
import com.centreal.bodyswitch.domain.auth.dto.request.SignupRequest;
import com.centreal.bodyswitch.domain.auth.dto.response.LoginResponse;
import com.centreal.bodyswitch.domain.auth.dto.response.SignupResponse;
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
                .orElseThrow(() -> new AdminException(AdminExceptionCode.USER_NOT_FOUND));

        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken(accessToken)
                .loginId(admin.getLoginId())
                .username(admin.getUsername())
                .build();

        return new LoginResult(loginResponse, refreshToken);
    }

    public LoginResult refreshToken(String refreshToken) {
        jwtTokenProvider.validateToken(refreshToken);
        Authentication authentication = jwtTokenProvider.getAuthentication(refreshToken);
        
        String newAccessToken = jwtTokenProvider.createAccessToken(authentication);
        String newRefreshToken = jwtTokenProvider.createRefreshToken(authentication);
        
        String loginId = jwtTokenProvider.getAuthentication(refreshToken).getName();
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new AdminException(AdminExceptionCode.USER_NOT_FOUND));
        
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
            throw new AdminException(AdminExceptionCode.USERNAME_ALREADY_EXISTS);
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

    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            SecurityContextHolder.getContext().setAuthentication(null);
            SecurityContextHolder.clearContext();
        }
    }

}
