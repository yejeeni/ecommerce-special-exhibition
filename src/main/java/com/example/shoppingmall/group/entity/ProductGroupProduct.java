package com.example.shoppingmall.group.entity;

import com.example.shoppingmall.product.entity.ProductInfo;
import jakarta.persistence.*;
import lombok.AccessLevel;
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
   * 생성 메서드
   */
  public static ProductGroupProduct createProductGroupProduct(ProductGroupInfo productGroupInfo, ProductInfo productInfo) {
    ProductGroupProduct productGroupProduct = new ProductGroupProduct();
    productGroupProduct.productGroupInfo = productGroupInfo;
    productGroupProduct.productInfo = productInfo;
    productGroupProduct.visible = true;
    return productGroupProduct;
  }
}
