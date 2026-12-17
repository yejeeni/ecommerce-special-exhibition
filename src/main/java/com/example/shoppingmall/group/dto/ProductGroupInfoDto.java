package com.example.shoppingmall.group.dto;

import jakarta.persistence.Column;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductGroupInfoDto {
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
