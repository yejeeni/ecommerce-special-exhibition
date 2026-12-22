package com.example.shoppingmall.pattern.dto;

import com.example.shoppingmall.pattern.entity.PatternType;
import com.example.shoppingmall.pattern.entity.ProductPatternInfo;
import lombok.Getter;

/**
 * 관리자 상단 패턴 목록 화면 출력용 DTO
 */
@Getter
public class AdminPatternInfoDto {

  private Long id;
  private String groupName;
  private String type;
  private String typeName;
  private Integer sortOrder;
  private Boolean visible;

  /**
   * PatternInfoDTO 생성자
   *
   * @param patternInfo 엔티티
   */
  public AdminPatternInfoDto(ProductPatternInfo patternInfo) {
    this.id = patternInfo.getId();
    this.groupName = patternInfo.getProductGroupInfo().getName();
    this.type = patternInfo.getType();
    this.typeName = PatternType.fromCode(patternInfo.getType()).getLabel();
    this.sortOrder = patternInfo.getSortOrder();
    this.visible = patternInfo.getVisible();
  }
}
