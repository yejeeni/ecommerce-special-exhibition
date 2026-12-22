package com.example.shoppingmall.group.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 기획전 기본 정보 응답 DTO.
 * 기획전 등록·수정 폼과 상품 선택 화면에서 사용한다.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProductGroupInfoDto {
    private Long id;
    private String brand;
    private String theme;
    private String name;
    private String image;
    private Boolean visible;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal discountRate;
}
