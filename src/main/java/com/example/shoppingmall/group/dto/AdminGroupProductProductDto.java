package com.example.shoppingmall.group.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 기획전 상품 등록 화면에 전달할 상품 DTO.
 * visible이 null이면 기획전에 미등록된 상품이고, true/false는 전시/비전시 상태를 의미한다.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminGroupProductProductDto {
    private Long productId;
    private String productName;
    private Integer price;
    private Boolean visible;    // <- ProductGroupProduct 엔티티의 전시여부
}
