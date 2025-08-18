package com.centreal.bodyswitch.domain.admin.constants;

import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AdminExceptionCode implements ResponseCode {
    USER_NOT_FOUND(HttpStatus.NOT_FOUND ,"해당 유저를 찾을 수 없습니다.", "USER_NOT_FOUND"),
    INVALID_CREDENTIALS(HttpStatus.BAD_REQUEST, "아이디 또는 비밀번호가 올바르지 않습니다.", "INVALID_CREDENTIALS"),
    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 존재하는 사용자명입니다.", "USERNAME_ALREADY_EXISTS");

    private final HttpStatus httpStatus;
    private final String message;
    private final String code;
}
