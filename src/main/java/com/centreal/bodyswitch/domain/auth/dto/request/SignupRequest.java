package com.centreal.bodyswitch.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignupRequest {
    
    @NotBlank(message = "로그인 ID는 필수입니다.")
    @Size(min = 3, max = 20, message = "로그인 ID는 3-20자 사이여야 합니다.")
    private String loginId;
    
    @NotBlank(message = "비밀번호는 필수입니다.")
    @Size(min = 6, max = 100, message = "비밀번호는 6-100자 사이여야 합니다.")
    private String password;
    
    @NotBlank(message = "사용자명은 필수입니다.")
    @Size(min = 2, max = 10, message = "사용자명은 2-10자 사이여야 합니다.")
    private String username;
}