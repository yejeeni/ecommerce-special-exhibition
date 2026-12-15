package com.example.shoppingmall.pattern.entity;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;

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
   * 생성메서드
   */
  public static ProductPatternInfo createProductPatternInfo(ProductGroupInfo productGroupInfo, String type, Integer sortOrder, Boolean visible) {
    ProductPatternInfo productPatternInfo = new ProductPatternInfo();
    productPatternInfo.productGroupInfo = productGroupInfo;
    productPatternInfo.type = type;
    productPatternInfo.sortOrder = sortOrder;
    productPatternInfo.visible = visible;
    return productPatternInfo;
  }
}
