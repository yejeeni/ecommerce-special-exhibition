package com.example.shoppingmall.pattern.dto;

import com.example.shoppingmall.pattern.entity.ProductPatternDetail;
import lombok.Getter;

/**
 * 관리자 패턴 상세 화면 출력용 DTO
 */
@Getter
public class AdminPatternDetailDto {

  private Long id;
  private Long patternInfoId;
  private String type; // img(이미지), text(텍스트), movie(동영상)
  private String image;
  private String description;
  private String movie; // 유튜브 퍼가기 태그
  private Boolean visible;


  public AdminPatternDetailDto(ProductPatternDetail detail) {
    this.id = detail.getId();
    this.patternInfoId = detail.getProductPatternInfo().getId();
    this.type = detail.getType();
    this.image = detail.getImage();
    this.description = detail.getDescription();
    this.movie = detail.getMovie();
    this.visible = detail.getVisible();
  }
}
