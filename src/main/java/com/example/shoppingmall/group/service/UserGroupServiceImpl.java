package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.group.repository.ProductGroupProductRepository;
import com.example.shoppingmall.product.entity.ProductInfo;
import com.example.shoppingmall.product.repository.ProductInfoRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserGroupServiceImpl implements UserGroupService{

    private final ProductGroupInfoRepository infoRepository;
    private final ProductGroupProductRepository productRepository;
    private final ProductInfoRepository productInfoRepository;

    @Override
    public ProductGroupInfo getGroup(Long groupId) {

        ProductGroupInfo group = infoRepository.findById(groupId).orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

        if (!Boolean.TRUE.equals(group.getVisible())) {
            throw new BusinessException(ErrorCode.GROUP_NOT_VISIBLE);
        }

        return group;
    }

    @Override
    public @Nullable Object getPattern(Long groupId) {
        return null;
    }

    @Override
    public Page<ProductInfo> getProduct(Long groupId, int productPage, int pageSize) {

        ProductGroupInfo group = infoRepository.findById(groupId).orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));
        if (!Boolean.TRUE.equals(group.getVisible())) {
            throw new BusinessException(ErrorCode.GROUP_NOT_VISIBLE);
        }

        PageRequest pageable = PageRequest.of(productPage-1, pageSize, Sort.by("productInfo.name"));
        return productInfoRepository.findVisibleProductsByGroupId(groupId, pageable);
    }
}
