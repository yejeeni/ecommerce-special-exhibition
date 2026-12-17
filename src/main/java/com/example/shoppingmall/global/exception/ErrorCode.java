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
  // 공통
  INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력값입니다."),
  INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),

  // common file용 -----------------------------------------------------------------------------------------------
  // 4XX 에러
  FILE_EMPTY(HttpStatus.BAD_REQUEST,                      "파일이 비어있습니다."),
  FILE_NAME_INVALID(HttpStatus.BAD_REQUEST,               "파일명이 올바르지 않습니다."),
  FILE_EXTENSION_INVALID(HttpStatus.BAD_REQUEST,          "파일확장자가 올바르지 않습니다."),

  FILE_NOT_FOUND(HttpStatus.NOT_FOUND,                    "파일을 찾을 수 없습니다."),

  // 5XX 에러
  FILE_STORE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR,     "파일 저장 중 I/O 실패했습니다."),
  FILE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR,    "파일 삭제 중 I/O 실패했습니다."),
  FILE_DIRECTORY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일 저장을 위한 디렉토리 생성에 실패했습니다."),
  FILE_READ_FAILED(HttpStatus.INTERNAL_SERVER_ERROR,      "파일을 읽을 수 없습니다."),
  FILE_PATH_INVALID(HttpStatus.INTERNAL_SERVER_ERROR,     "파일 경로가 올바르지 않습니다."),
  // ------------------------------------------------------------------------------------------------------------

  // Group (관리자)용 -----------------------------------------------------------------------------------------------
  // 4xx
  GROUP_NOT_FOUND(HttpStatus.NOT_FOUND, "기획전 정보를 찾을 수 없습니다."),


  // 5xx

  // ------------------------------------------------------------------------------------------------------------

  // Pattern (관리자)용 ---------------------------------------------------------------------------------------------
  // 4xx
  PATTERN_NOT_FOUND(HttpStatus.NOT_FOUND, "패턴 정보를 찾을 수 없습니다.");
  // ------------------------------------------------------------------------------------------------------------

  private final HttpStatus status;
  private final String message;
}
