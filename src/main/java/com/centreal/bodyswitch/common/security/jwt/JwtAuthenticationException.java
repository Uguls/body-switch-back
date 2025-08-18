package com.centreal.bodyswitch.common.security.jwt;

import com.centreal.bodyswitch.common.exception.BaseException;
import com.centreal.bodyswitch.common.response.ResponseCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class JwtAuthenticationException extends BaseException {
	private final ResponseCode responseCode;
	private final HttpStatus httpStatus;

	public JwtAuthenticationException(ResponseCode responseCode) {
		this.responseCode = responseCode;
		this.httpStatus = responseCode.getHttpStatus();
	}
}