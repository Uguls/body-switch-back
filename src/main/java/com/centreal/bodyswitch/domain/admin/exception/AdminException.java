package com.centreal.bodyswitch.domain.admin.exception;

import com.centreal.bodyswitch.common.exception.BaseException;
import com.centreal.bodyswitch.common.response.ResponseCode;
import com.centreal.bodyswitch.domain.admin.entity.Admin;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AdminException extends BaseException {
    private final ResponseCode responseCode;
    private final HttpStatus httpStatus;

    public AdminException(ResponseCode responseCode) {
        this.responseCode = responseCode;
        this.httpStatus = responseCode.getHttpStatus();
    }
}
