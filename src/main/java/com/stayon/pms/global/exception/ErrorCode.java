package com.stayon.pms.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    PROPERTY_NOT_FOUND(HttpStatus.NOT_FOUND, "PROPERTY-001", "숙소를 찾을 수 없습니다"),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON-001", "입력값이 올바르지 않습니다"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON-999", "서버 오류");

    private final HttpStatus httpStatus;    // HttpStatus
    private final String code;              // ErrorCode
    private final String message;           // ErrorMessage
}

