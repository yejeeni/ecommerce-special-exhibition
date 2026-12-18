package com.example.shoppingmall.group.entity;

import com.example.shoppingmall.product.entity.ProductInfo;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;

/**
 * 기획전과 상품의 연결 관계를 저장하는 엔티티.
 * 상품의 기획전 전시여부를 함께 관리한다.
 */
@Entity
@Table(name = "PRODUCTGROUPPRODUCT")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductGroupProduct {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "PRDGRPRDIDX")
  private Long id;

  @ManyToOne(fetch = LAZY)
  @JoinColumn(name = "PRDGRIDX", nullable = false)
  private ProductGroupInfo productGroupInfo;

  @ManyToOne(fetch = LAZY)
  @JoinColumn(name = "PRDIDX", nullable = false)
  private ProductInfo productInfo;

  @Column(name = "PRDGRPRDVIEW")
  private Boolean visible;

  /**
   * 빌더로만 기획전-상품 매핑 엔티티를 생성한다.
   *
   * @param productGroupInfo 연결할 기획전
   * @param productInfo      연결할 상품
   * @param visible          기획전 내 전시여부
   */
  @Builder
  private ProductGroupProduct(ProductGroupInfo productGroupInfo, ProductInfo productInfo, Boolean visible) {
    this.productGroupInfo = productGroupInfo;
    this.productInfo = productInfo;
    this.visible = visible;
  }

  /**
   * 기획전 내 상품 전시여부를 변경한다.
   *
   * @param visible 변경할 전시여부
   */
  public void changeVisible(Boolean visible) {
    this.visible = visible;
  }
}
