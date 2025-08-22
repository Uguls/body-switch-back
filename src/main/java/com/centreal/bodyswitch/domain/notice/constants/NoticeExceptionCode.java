package com.centreal.bodyswitch.domain.notice.constants;

import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum NoticeExceptionCode implements ResponseCode {
    NOTICE_NOT_FOUND(HttpStatus.CONFLICT, "이미 존재하는 사용자명입니다.", "NOTICE_NOT_FOUND");

    private final HttpStatus httpStatus;
    private final String message;
    private final String code;
}
