package com.example.shoppingmall.global.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API 목록 응답을 감싸는 공통 응답 객체
 * 배열을 바로 반환하지 않고 {@code { "data": [...] }} 형태로 감싸서 반환
 * 단건 응답은 감싸지 않고 DTO를 그대로 반환
 */
@Getter
@AllArgsConstructor
public class Result<T> {
  private T data;
}
