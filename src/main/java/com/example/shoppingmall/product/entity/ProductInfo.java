package com.example.shoppingmall.product.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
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
   * 생성자 (빌더로만 생성)
   */
  @Builder
  private ProductInfo(String brand, String category, String name, Integer price, String image, Boolean visible) {
    this.brand = brand;
    this.category = category;
    this.name = name;
    this.price = price;
    this.image = image;
    this.visible = visible;
  }
}
