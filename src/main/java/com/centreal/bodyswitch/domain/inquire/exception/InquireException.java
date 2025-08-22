package com.centreal.bodyswitch.domain.inquire.exception;

import com.centreal.bodyswitch.common.exception.BaseException;
import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class InquireException extends BaseException {
    private final ResponseCode responseCode;
    private final HttpStatus httpStatus;

    public InquireException(ResponseCode responseCode) {
        this.responseCode = responseCode;
        this.httpStatus = responseCode.getHttpStatus();
    }
}
