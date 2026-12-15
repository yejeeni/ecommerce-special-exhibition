package com.example.shoppingmall.product.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "PRODUCTINFO")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "PRDIDX")
  private Long id;

  @Column(name = "PRDBR")
  private String brand;

  @Column(name = "PRDCTGR")
  private String category;

  @Column(name = "PRDNAME", nullable = false)
  private String name;

  @Column(name = "PRDPRC")
  private Integer price;

  @Column(name = "PRDVIEW")
  private Boolean visible;

  @Column(name = "PRDIMG")
  private String image;

  /**
   * 생성메서드
   */
  public static ProductInfo createProductInfo(String brand, String category, String name, Integer price, String image) {
    ProductInfo product = new ProductInfo();
    product.brand = brand;
    product.category = category;
    product.name = name;
    product.price = price;
    product.image = image;
    product.visible = true;
    return product;
  }
}
