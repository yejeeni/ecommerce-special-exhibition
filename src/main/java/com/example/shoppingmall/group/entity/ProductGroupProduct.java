package com.example.shoppingmall.group.entity;

import com.example.shoppingmall.product.entity.ProductInfo;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;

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
   * 생성자 (빌더로만 생성)
   */
  @Builder
  private ProductGroupProduct(ProductGroupInfo productGroupInfo, ProductInfo productInfo, Boolean visible) {
    this.productGroupInfo = productGroupInfo;
    this.productInfo = productInfo;
    this.visible = visible;
  }

  public void changeVisible(Boolean visible) {
    this.visible = visible;
  }
}
