package com.stayon.pms.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    PROPERTY_NOT_FOUND(HttpStatus.NOT_FOUND, "PROPERTY-001", "숙소를 찾을 수 없습니다"),
    PROPERTY_HAS_ROOM_TYPES(HttpStatus.CONFLICT, "PROPERTY-002", "객실 타입이 있는 숙소는 삭제할 수 없습니다"),
    INVALID_OCCUPANCY(HttpStatus.BAD_REQUEST, "ROOMTYPE-001", "최대 인원은 기준 인원 이상이어야 합니다"),
    ROOM_TYPE_NOT_FOUND(HttpStatus.NOT_FOUND, "ROOMTYPE-002", "객실 타입을 찾을 수 없습니다"),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON-001", "입력값이 올바르지 않습니다"),
    DATA_CONFLICT(HttpStatus.CONFLICT, "COMMON-002", "다른 데이터와 충돌하여 처리할 수 없습니다"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON-999", "서버 오류");

    private final HttpStatus httpStatus;    // HttpStatus
    private final String code;              // ErrorCode
    private final String message;           // ErrorMessage
}

