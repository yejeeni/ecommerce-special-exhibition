package com.example.shoppingmall.group.dto;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;

/**
 * 사용자 기획전 목록 화면 출력용 DTO
 */
@Getter
public class GroupListDto {

  private Long id;
  private String name;
  private String image;
  private LocalDate startDate;
  private LocalDate endDate;
  private BigDecimal discountRate;

  public GroupListDto(ProductGroupInfo groupInfo) {
    this.id = groupInfo.getId();
    this.name = groupInfo.getName();
    this.image = groupInfo.getImage();
    this.startDate = groupInfo.getStartDate();
    this.endDate = groupInfo.getEndDate();
    this.discountRate = groupInfo.getDiscountRate();
  }
}
