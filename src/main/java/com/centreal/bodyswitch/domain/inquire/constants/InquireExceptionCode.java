package com.centreal.bodyswitch.domain.inquire.constants;

import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum InquireExceptionCode implements ResponseCode {
    INQUIRE_NOT_FOUND(HttpStatus.CONFLICT, "이미 존재하는 사용자명입니다.", "INQUIRE_NOT_FOUND");

    private final HttpStatus httpStatus;
    private final String message;
    private final String code;
}
