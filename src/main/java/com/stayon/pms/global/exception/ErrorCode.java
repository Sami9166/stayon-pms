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
    ROOM_TYPE_HAS_PRODUCT(HttpStatus.CONFLICT, "ROOMTYPE-003", "상품이 있는 객실 타입은 삭제할 수 없습니다"),
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "PRODUCT-001", "상품을 찾을 수 없습니다"),
    INVALID_PRODUCT_TIME(HttpStatus.BAD_REQUEST, "PRODUCT-002", "숙박은 입실·퇴실 시각, 대실은 이용 시간과 운영 시간이 필요합니다"),
    INVALID_OPERATING_HOURS(HttpStatus.BAD_REQUEST, "PRODUCT-003", "이용 시간은 운영 시간 안에 들어가야 합니다"),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON-001", "입력값이 올바르지 않습니다"),
    DATA_CONFLICT(HttpStatus.CONFLICT, "COMMON-002", "다른 데이터와 충돌하여 처리할 수 없습니다"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON-999", "서버 오류");
    private final HttpStatus httpStatus;    // HttpStatus
    private final String code;              // ErrorCode
    private final String message;           // ErrorMessage
}

