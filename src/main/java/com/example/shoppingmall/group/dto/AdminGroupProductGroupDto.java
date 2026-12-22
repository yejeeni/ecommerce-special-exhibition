package com.example.shoppingmall.group.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 기획전 상품 등록 화면에 전달할 기획전 요약 DTO.
 * ID, 브랜드, 할인율만 포함한다.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminGroupProductGroupDto {
    private Long id;
    private String brand;
    private BigDecimal discountRate;
}
