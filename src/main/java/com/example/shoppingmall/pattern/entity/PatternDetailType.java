package com.example.shoppingmall.pattern.entity;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 상단 패턴 상세 타입 (PRODUCTPATTERNDETAIL.PTDETAILTYPE)
 */
@Getter
@RequiredArgsConstructor
public enum PatternDetailType {
  IMG("img", "이미지"),
  TEXT("text", "텍스트"),
  MOVIE("movie", "동영상");

  private final String code; // DB에 저장되는 값
  private final String label; // 화면에 보여줄 이름

  /**
   * DB 값(code)으로 패턴 상세 타입 찾기
   *
   * @param code img, text, movie
   * @return 패턴 상세 타입
   * @throws BusinessException 없는 code이면 INVALID_INPUT
   */
  public static PatternDetailType fromCode(String code) {
    return Arrays.stream(values())
        .filter(type -> type.code.equals(code))
        .findFirst()
        .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INPUT));
  }
}
