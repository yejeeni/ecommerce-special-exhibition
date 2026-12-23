package com.example.shoppingmall.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 비즈니스 예외의 에러 코드 목록 이름은 도메인_상황 형태로 설정
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
  // 공통
  INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력값입니다."),
  INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),

  // common file용 -----------------------------------------------------------------------------------------------
  // 4XX 에러
  FILE_EMPTY(HttpStatus.BAD_REQUEST, "파일이 비어있습니다."),
  FILE_NAME_INVALID(HttpStatus.BAD_REQUEST, "파일명이 올바르지 않습니다."),
  FILE_EXTENSION_INVALID(HttpStatus.BAD_REQUEST, "파일확장자가 올바르지 않습니다."),

  FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "파일을 찾을 수 없습니다."),

  // 5XX 에러
  FILE_STORE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일 저장 중 I/O 실패했습니다."),
  FILE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일 삭제 중 I/O 실패했습니다."),
  FILE_DIRECTORY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일 저장을 위한 디렉토리 생성에 실패했습니다."),
  FILE_READ_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일을 읽을 수 없습니다."),
  FILE_PATH_INVALID(HttpStatus.INTERNAL_SERVER_ERROR, "파일 경로가 올바르지 않습니다."),
  // ------------------------------------------------------------------------------------------------------------

  // Group (관리자)용 -----------------------------------------------------------------------------------------------
  // 4xx
  GROUP_NOT_FOUND(HttpStatus.NOT_FOUND, "기획전 정보를 찾을 수 없습니다."),
  PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "상품 정보를 찾을 수 없습니다."),
  GROUP_PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "기획전에 등록된 상품을 찾을 수 없습니다."),

  GROUP_PRODUCT_REQUEST_INVALID(HttpStatus.BAD_REQUEST, "상품 변경 요청 값이 올바르지 않습니다."),
  GROUP_PRODUCT_DUPLICATE_REQUEST(HttpStatus.BAD_REQUEST, "같은 상품이 중복 요청되었습니다."),

  GROUP_PRODUCT_BRAND_MISMATCH(HttpStatus.BAD_REQUEST, "해당 기획전 브랜드의 상품이 아닙니다."),
  GROUP_PRODUCT_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 기획전에 등록된 상품입니다."),
  GROUP_PRODUCT_DELETE_ADD_CONFLICT(HttpStatus.CONFLICT, "삭제와 추가에 동시에 요청된 상품입니다."),

  // 5xx
  GROUP_PRODUCT_SAVE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "기획전 상품 저장에 실패했습니다."),

  // ------------------------------------------------------------------------------------------------------------

  // Group (사용자)용 -----------------------------------------------------------------------------------------------
  // 4xx
  GROUP_NOT_VISIBLE(HttpStatus.BAD_REQUEST, "해당 기획전은 전시상태가 아닙니다."),

  // 5xx

  // ------------------------------------------------------------------------------------------------------------

  // Pattern (관리자)용 ---------------------------------------------------------------------------------------------
  // 4xx
  PATTERN_NOT_FOUND(HttpStatus.NOT_FOUND, "패턴 정보를 찾을 수 없습니다."),
  PATTERN_DETAIL_NOT_FOUND(HttpStatus.NOT_FOUND, "패턴 상세 정보를 찾을 수 없습니다."),
  PATTERN_DETAIL_MIN_COUNT_NOT_MET(HttpStatus.BAD_REQUEST, "패턴 타입별 전시 상세 개수가 맞지 않습니다. (2단이미지 2개, 4단이미지 4개, 텍스트/동영상 1개)"),
  PATTERN_DETAIL_MOVIE_URL_INVALID(HttpStatus.BAD_REQUEST, "동영상은 유튜브 퍼가기 태그로 추가해주세요. (예: <iframe src=\"https://www.youtube.com/embed/...\"></iframe>)");
  // ------------------------------------------------------------------------------------------------------------

  private final HttpStatus status;
  private final String message;
}
