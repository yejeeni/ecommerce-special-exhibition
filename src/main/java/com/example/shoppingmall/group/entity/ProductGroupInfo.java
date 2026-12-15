package com.example.shoppingmall.group.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "PRODUCTGROUPINFO")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductGroupInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "PRDGRIDX")
  private Long id;

  @Column(name = "PRDGRBR")
  private String brand;

  @Column(name = "PRDGRTM")
  private String theme;

  @Column(name = "PRDGRNAME", nullable = false)
  private String name;

  @Column(name = "PRDGRIMG")
  private String image;

  @Column(name = "PRDGRVIEW")
  private Boolean visible;

  @Column(name = "PRDGRSTART")
  private LocalDate startDate;

  @Column(name = "PRDGREND")
  private LocalDate endDate;

  @Column(name = "PRDGRSALE", precision = 5, scale = 2)
  private BigDecimal discountRate;

  /**
   * 생성메서드
   */
  public static ProductGroupInfo createProductGroupInfo(String brand, String theme, String name, String image, LocalDate startDate,
      LocalDate endDate, BigDecimal discountRate) {
    ProductGroupInfo productGroupInfo = new ProductGroupInfo();
    productGroupInfo.brand = brand;
    productGroupInfo.theme = theme;
    productGroupInfo.name = name;
    productGroupInfo.image = image;
    productGroupInfo.startDate = startDate;
    productGroupInfo.endDate = endDate;
    productGroupInfo.discountRate = discountRate;
    productGroupInfo.visible = true;
    return productGroupInfo;
  }
}
