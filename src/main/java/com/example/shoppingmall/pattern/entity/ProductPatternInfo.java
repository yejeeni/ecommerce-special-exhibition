package com.example.shoppingmall.pattern.entity;

import static jakarta.persistence.FetchType.LAZY;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "PRODUCTPATTERNINFO")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductPatternInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "PRDPTIDX")
  private Long id;

  @ManyToOne(fetch = LAZY)
  @JoinColumn(name = "PRDGRIDX", nullable = false)
  private ProductGroupInfo productGroupInfo;

  @Column(name = "PRDPTTYPE")
  private String type; // img1(2단이미지), img2(4단이미지), text(텍스트), movie(동영상)

  @Column(name = "PRDPTSORT")
  private Integer sortOrder;

  @Column(name = "PRDPTVIEW")
  private Boolean visible;


  /**
   * 생성자 (빌더로만 생성)
   */
  @Builder
  private ProductPatternInfo(ProductGroupInfo productGroupInfo, String type, Integer sortOrder, Boolean visible) {
    this.productGroupInfo = productGroupInfo;
    this.type = type;
    this.sortOrder = sortOrder;
    this.visible = visible;
  }

  //==비즈니스 로직==//

  /**
   * 전시여부 변경
   */
  public void changeVisible(Boolean visible) {
    this.visible = visible;
  }
}
