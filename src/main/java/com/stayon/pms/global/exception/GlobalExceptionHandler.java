package com.stayon.pms.global.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<ErrorResponse> toResponse(ErrorCode code){
        return ResponseEntity.status(code.getHttpStatus()).body(ErrorResponse.from(code));
    }
    private ResponseEntity<ErrorResponse> toResponse(ErrorCode code, String s){
        return ResponseEntity.status(code.getHttpStatus()).body(ErrorResponse.of(code, s));
    }

    // CustomException
    // spring의 ResponseEntityExceptionHandler는 메서드들이 protected 그러므로 관례상 protected
    @ExceptionHandler(CustomException.class)
    protected ResponseEntity<ErrorResponse> handleCustomException(CustomException e){
        return toResponse(e.getErrorCode());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException e){
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return toResponse(ErrorCode.INVALID_INPUT, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    protected ResponseEntity<ErrorResponse> handleNotReadableException(){
        return toResponse(ErrorCode.INVALID_INPUT);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    protected ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException e){
        log.warn("Data integrity violation", e);
        return toResponse(ErrorCode.DATA_CONFLICT);
    }

    // spring이 문자열을 날짜로 못 바꿀 때 예외처리
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    protected ResponseEntity<ErrorResponse> handleArgumentTypeMismatchException(){
        return toResponse(ErrorCode.INVALID_INPUT);
    }

    // spring이 from, to같은 request parameter를 못 찾을 때
    @ExceptionHandler(MissingServletRequestParameterException.class)
    protected ResponseEntity<ErrorResponse> handleMissingServletRequest(){
        return toResponse(ErrorCode.INVALID_INPUT);
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<ErrorResponse> handleException(Exception e){
        log.error("Unhandled exception", e);    // log로 어떤 Exception인지 보여줌.
        return toResponse(ErrorCode.INTERNAL_ERROR);
    }


}
