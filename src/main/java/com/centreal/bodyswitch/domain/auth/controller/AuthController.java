package com.centreal.bodyswitch.domain.auth.controller;

import com.centreal.bodyswitch.domain.auth.dto.request.LoginRequest;
import com.centreal.bodyswitch.domain.auth.dto.request.SignupRequest;
import com.centreal.bodyswitch.domain.auth.dto.response.LoginResponse;
import com.centreal.bodyswitch.domain.auth.dto.response.SignupResponse;
import com.centreal.bodyswitch.domain.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(@RequestBody SignupRequest request) {
        SignupResponse response = authService.signup(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        AuthService.LoginResult loginResult = authService.login(request);
        
        // RefreshToken을 HttpOnly 쿠키로 설정
        Cookie refreshTokenCookie = new Cookie("refreshToken", loginResult.getRefreshToken());
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(false); // 개발환경용, 프로덕션에서는 true
        refreshTokenCookie.setPath("/");
        refreshTokenCookie.setMaxAge(7 * 24 * 60 * 60); // 7일
        response.addCookie(refreshTokenCookie);
        
        return ResponseEntity.ok(loginResult.getLoginResponse());
    }

    @PostMapping("/refresh")
    @Operation(summary = "토큰 갱신", description = "쿠키의 Refresh Token으로 새로운 Access Token을 발급받습니다.")
    public ResponseEntity<LoginResponse> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        // 쿠키에서 refreshToken 추출
        String refreshToken = null;
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }
        
        if (refreshToken == null) {
            return ResponseEntity.badRequest().build();
        }
        
        AuthService.LoginResult loginResult = authService.refreshToken(refreshToken);
        
        // 새로운 RefreshToken을 쿠키로 설정
        Cookie newRefreshTokenCookie = new Cookie("refreshToken", loginResult.getRefreshToken());
        newRefreshTokenCookie.setHttpOnly(true);
        newRefreshTokenCookie.setSecure(false); // 개발환경용, 프로덕션에서는 true
        newRefreshTokenCookie.setPath("/");
        newRefreshTokenCookie.setMaxAge(7 * 24 * 60 * 60); // 7일
        response.addCookie(newRefreshTokenCookie);
        
        return ResponseEntity.ok(loginResult.getLoginResponse());
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        // 쿠키에서 refreshToken 추출
        String refreshToken = null;
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }
        
        authService.logout(refreshToken);
        
        // RefreshToken 쿠키 삭제
        Cookie refreshTokenCookie = new Cookie("refreshToken", null);
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(false); // 개발환경용, 프로덕션에서는 true
        refreshTokenCookie.setPath("/");
        refreshTokenCookie.setMaxAge(0); // 즉시 삭제
        response.addCookie(refreshTokenCookie);
        
        return ResponseEntity.ok("로그아웃에 성공하였습니다.");
    }


}
