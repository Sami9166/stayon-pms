package com.stayon.pms.global.exception;

import lombok.Builder;
import org.springframework.http.ResponseEntity;

@Builder
public record ErrorResponse(
        int status,
        String code,
        String message
) {
    public static ErrorResponse from(ErrorCode e){
        return ErrorResponse.builder()
                        .status(e.getHttpStatus().value())
                        .code(e.getCode())
                        .message(e.getMessage())
                        .build();
    }

    public static ErrorResponse of(ErrorCode e, String s){
        return ErrorResponse.builder()
                .status(e.getHttpStatus().value())
                .code(e.getCode())
                .message(s)
                .build();
    }
}
