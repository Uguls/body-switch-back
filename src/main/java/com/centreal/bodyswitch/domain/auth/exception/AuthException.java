package com.centreal.bodyswitch.domain.auth.exception;

import com.centreal.bodyswitch.common.exception.BaseException;
import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AuthException extends BaseException {
    private final ResponseCode responseCode;
    private final HttpStatus httpStatus;

    public AuthException(ResponseCode responseCode) {
        this.responseCode = responseCode;
        this.httpStatus = responseCode.getHttpStatus();
    }
}
