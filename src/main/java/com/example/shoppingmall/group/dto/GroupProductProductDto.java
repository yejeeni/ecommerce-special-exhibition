package com.example.shoppingmall.group.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupProductProductDto {
    private Long productId;
    private String productName;
    private Integer price;
    private Boolean visible;    // <- ProductGroupProduct 엔티티의 전시여부
}
