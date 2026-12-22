package com.example.shoppingmall.global.exception;

import lombok.Getter;

/**
 * 비즈니스 규칙 위반 시 던지는 공통 예외 에러 코드와 HTTP 상태는 ErrorCode 에서 관리
 */
@Getter
public class BusinessException extends RuntimeException {

  private final ErrorCode errorCode;

  public BusinessException(ErrorCode errorCode) {
    super(errorCode.getMessage());
    this.errorCode = errorCode;
  }

  public BusinessException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }
}
