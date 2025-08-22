package com.centreal.bodyswitch.domain.event.constants;

import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum EventExceptionCode implements ResponseCode {
    EVENT_NOT_FOUND(HttpStatus.NOT_FOUND, "이벤트를 찾을 수 없습니다.", "EVENT_NOT_FOUND"),
    IMAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "이미지를 찾을 수 없습니다.", "IMAGE_NOT_FOUND"),
    INVALID_FILE_PATH(HttpStatus.NOT_FOUND, "잘못된 파일 경로입니다.", "INVALID_FILE_PATH");

    private final HttpStatus httpStatus;
    private final String message;
    private final String code;
}
