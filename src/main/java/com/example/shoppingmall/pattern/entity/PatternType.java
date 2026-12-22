package com.example.shoppingmall.pattern.entity;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 상단 패턴 타입 (PRODUCTPATTERNINFO.PRDPTTYPE)
 */
@Getter
@RequiredArgsConstructor
public enum PatternType {
  IMG1("img1", "2단이미지", 2),
  IMG2("img2", "4단이미지", 4),
  TEXT("text", "텍스트", 1),
  MOVIE("movie", "동영상", 1);

  private final String code; // DB에 저장되는 값
  private final String label; // 화면에 보여줄 이름
  private final int count; // 전시해야 하는 상세 개수

  /**
   * DB 값(code)으로 패턴 타입 찾기
   *
   * @param code img1, img2, text, movie
   * @return 패턴 타입
   * @throws BusinessException 없는 code이면 INVALID_INPUT
   */
  public static PatternType fromCode(String code) {
    return Arrays.stream(values())
        .filter(type -> type.code.equals(code))
        .findFirst()
        .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INPUT));
  }
}
