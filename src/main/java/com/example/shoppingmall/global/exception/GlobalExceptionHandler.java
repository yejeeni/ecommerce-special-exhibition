package com.example.shoppingmall.global.exception;

import com.example.shoppingmall.global.common.ErrorResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * API 전역 예외 처리
 * <p>
 * 발생한 예외를 ErrorResult로 변환해서 반환
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

  /**
   * 비즈니스 예외
   */
  @ExceptionHandler
  public ResponseEntity<ErrorResult> businessExHandle(BusinessException e) {
    ErrorCode errorCode = e.getErrorCode();
    ErrorResult errorResult = new ErrorResult(errorCode.name(), e.getMessage());
    return new ResponseEntity<>(errorResult, errorCode.getStatus());
  }

  /**
   * @Valid 검증 실패
   */
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ExceptionHandler
  public ErrorResult validationExHandle(MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getFieldError().getDefaultMessage();
    log.warn("Validation Failed: {}", message);
    return new ErrorResult(ErrorCode.INVALID_INPUT.name(), message);
  }

  /**
   * 요청 형식 오류 json 파싱 실패, 파라미터 불일치, 필수 파라미터 누락
   */
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ExceptionHandler({
      HttpMessageNotReadableException.class,
      MethodArgumentTypeMismatchException.class,
      MissingServletRequestParameterException.class
  })
  public ErrorResult badRequestExHandle(Exception e) {
    log.warn("Bad Request ExHandle: {}", e.getMessage());
    return new ErrorResult(ErrorCode.INVALID_INPUT.name(),
        ErrorCode.INVALID_INPUT.getMessage());
  }

  /**
   * 처리하지 못한 예외 (500)
   */
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  @ExceptionHandler
  public ErrorResult exHandle(Exception e) {
    log.error("ExceptionHandle: ", e);
    ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
    return new ErrorResult(errorCode.name(), errorCode.getMessage());
  }
}
