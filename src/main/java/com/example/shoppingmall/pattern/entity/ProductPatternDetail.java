package com.example.shoppingmall.pattern.entity;

import com.example.shoppingmall.product.entity.ProductInfo;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "PRODUCTPATTERNDETAIL")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductPatternDetail {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "PTDETAILIDX")
  private Long id;

  @ManyToOne(fetch = LAZY)
  @JoinColumn(name = "PRDPTIDX", nullable = false)
  private ProductPatternInfo productPatternInfo;

  @Column(name = "PTDETAILTYPE")
  private String type; // img(이미지), text(텍스트), movie(동영상)

  @Column(name = "PTDETAILIMG")
  private String image;

  @Column(name = "PTDETAILDESC", length = 4000)
  private String description;

  @Column(name = "PTDETAILMV")
  private String movie; // 유튜브 퍼가기 태그

  @ManyToOne(fetch = LAZY)
  @JoinColumn(name = "PRDIDX")
  private ProductInfo productInfo; // 상품 연결이 없는 상세는 null

  @Column(name = "PTDETAILVIEW")
  private Boolean visible;

  /**
   * 생성메서드
   */
  public static ProductPatternDetail createProductPatternDetail(ProductPatternInfo productPatternInfo, String type,
      String image, String description, String movie,
      ProductInfo productInfo, Boolean visible) {
    ProductPatternDetail detail = new ProductPatternDetail();
    detail.productPatternInfo = productPatternInfo;
    detail.type = type;
    detail.image = image;
    detail.description = description;
    detail.movie = movie;
    detail.productInfo = productInfo;
    detail.visible = visible;
    return detail;
  }
}
