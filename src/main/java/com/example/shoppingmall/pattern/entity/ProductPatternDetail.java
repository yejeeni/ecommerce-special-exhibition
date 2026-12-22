package com.example.shoppingmall.pattern.entity;

import static jakarta.persistence.FetchType.LAZY;

import com.example.shoppingmall.product.entity.ProductInfo;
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

  @Column(name = "PTDETAILMV", length = 1000)
  private String movie; // 유튜브 퍼가기 태그

  @ManyToOne(fetch = LAZY)
  @JoinColumn(name = "PRDIDX")
  private ProductInfo productInfo; // 상품 연결이 없는 상세는 null

  @Column(name = "PTDETAILVIEW")
  private Boolean visible;

  /**
   * 생성자 (빌더로만 생성)
   */
  @Builder
  private ProductPatternDetail(ProductPatternInfo productPatternInfo, String type, String image, String description, String movie,
      ProductInfo productInfo, Boolean visible) {
    this.productPatternInfo = productPatternInfo;
    this.type = type;
    this.image = image;
    this.description = description;
    this.movie = movie;
    this.productInfo = productInfo;
    this.visible = visible;
  }

  // 비즈니스로직

  /**
   * 패턴 상세 내용 변경
   */
  public void change(String type, String image, String description, String movie, Boolean visible) {
    this.type = type;
    this.image = image;
    this.description = description;
    this.movie = movie;
    this.visible = visible;
  }
}
