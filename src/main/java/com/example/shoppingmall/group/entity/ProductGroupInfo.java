package com.example.shoppingmall.group.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 기획전 기본 정보를 저장하는 엔티티.
 * 브랜드, 테마, 이름, 이미지, 전시 기간, 할인율을 관리한다.
 */
@Entity
@Table(name = "PRODUCTGROUPINFO")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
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
   * 신규 기획전 엔티티를 생성한다. 생성 시 전시여부는 true로 설정된다.
   *
   * @param brand        기획전 브랜드
   * @param theme        기획전 테마
   * @param name         기획전 이름
   * @param image        기획전 이미지 경로
   * @param startDate    전시 시작일
   * @param endDate      전시 종료일
   * @param discountRate 기획전 할인율
   * @return 생성된 기획전 엔티티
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
