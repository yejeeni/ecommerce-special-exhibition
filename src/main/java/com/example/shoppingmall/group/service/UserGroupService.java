package com.example.shoppingmall.group.service;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.product.entity.ProductInfo;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;

public interface UserGroupService {
    ProductGroupInfo getGroup(Long groupId);

    @Nullable Object getPattern(Long groupId);

    Page<ProductInfo> getProduct(Long groupId, int productPage, int pageSize);
}
