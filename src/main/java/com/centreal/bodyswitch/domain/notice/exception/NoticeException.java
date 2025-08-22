package com.centreal.bodyswitch.domain.notice.exception;

import com.centreal.bodyswitch.common.exception.BaseException;
import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class NoticeException extends BaseException {
    private final ResponseCode responseCode;
    private final HttpStatus httpStatus;

    public NoticeException(ResponseCode responseCode) {
        this.responseCode = responseCode;
        this.httpStatus = responseCode.getHttpStatus();
    }
}
