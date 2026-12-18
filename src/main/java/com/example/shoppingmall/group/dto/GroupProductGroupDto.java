package com.example.shoppingmall.group.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupProductGroupDto {
    private Long id;
    private String brand;
    private BigDecimal discountRate;
}
