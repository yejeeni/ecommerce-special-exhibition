package com.example.shoppingmall.global.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API 에러 응답 객체
 * 예외 발생 시 {@code { "code": "...", "message": "..." }} 형태의 JSON으로 반환
 */
@Getter
@AllArgsConstructor
public class ErrorResult {
  private String code;
  private String message;
}
