package com.example.shoppingmall.group.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@NoArgsConstructor
public class SaveProductsDto {
    private List<GroupProduct> added;
    private List<GroupProduct> updated;
    private List<Long> deleted;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class GroupProduct {
        Long productId;
        Boolean visible;
    }
}
