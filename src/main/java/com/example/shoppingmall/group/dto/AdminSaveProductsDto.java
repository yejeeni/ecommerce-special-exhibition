package com.example.shoppingmall.group.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 기획전 상품 변경분 요청 DTO.
 * 전체 목록 대신 추가·수정·삭제된 항목만 전달한다.
 */
@Getter
@NoArgsConstructor
public class AdminSaveProductsDto {
    private List<GroupProduct> added;
    private List<GroupProduct> updated;
    private List<Long> deleted;

    /**
     * 추가 또는 수정 대상 상품 한 건을 표현하는 DTO.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class GroupProduct {
        Long productId;
        Boolean visible;
    }
}
