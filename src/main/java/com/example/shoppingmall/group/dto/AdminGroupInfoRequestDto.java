package com.example.shoppingmall.group.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 기획전 생성·수정 요청 정보를 담는 DTO.
 * 이미지 파일은 컨트롤러에서 별도 파라미터로 전달받는다.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminGroupInfoRequestDto {
    private String brand;
    private String theme;
    private String name;
    private Boolean visible;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private BigDecimal discountRate;
}
