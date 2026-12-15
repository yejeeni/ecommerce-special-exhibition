package com.example.shoppingmall.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 비즈니스 예외의 에러 코드 목록
 * 이름은 도메인_상황 형태로 설정
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
  EXHIBITION_NOT_FOUND(HttpStatus.NOT_FOUND, "기획전을 찾을 수 없습니다."); // 예시이므로 실제 코드 추가 후 삭제

  private final HttpStatus status;
  private final String message;
}
