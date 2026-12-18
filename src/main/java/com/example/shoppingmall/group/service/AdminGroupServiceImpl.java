package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.GroupProductProductDto;
import com.example.shoppingmall.group.dto.ProductGroupInfoDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.entity.ProductGroupProduct;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.group.repository.ProductGroupProductRepository;
import com.example.shoppingmall.product.entity.ProductInfo;
import com.example.shoppingmall.product.repository.ProductInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AdminGroupServiceImpl implements AdminGroupService {

    private final ProductGroupInfoRepository infoRepository;
    private final ProductGroupProductRepository productRepository;

    private final ProductInfoRepository productInfoRepository;  // 다른 도메인의 레포지토리

    @Override
    public ProductGroupInfoDto selectGroup(Long id) {
        // 입력받은 id에 해당하는 기획전이 없다면 예외처리
        ProductGroupInfo entity = infoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

        return ProductGroupInfoDto.builder()
                .id(entity.getId())
                .brand(entity.getBrand())
                .theme(entity.getTheme())
                .name(entity.getName())
                .image(entity.getImage())
                .visible(entity.getVisible())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .discountRate(entity.getDiscountRate())
                .build();
    }

    @Override
    public List<GroupProductProductDto> selectProducts(Long groupId) {

        ProductGroupInfo group = infoRepository.findById(groupId).orElseThrow(
                () -> new BusinessException(ErrorCode.GROUP_NOT_FOUND)
        );

        List<ProductInfo> productInfos = productInfoRepository.findAllByBrand(group.getBrand());
        List<ProductGroupProduct> productGroupProducts = productRepository.findAllByProductGroupInfo(group);

        List<GroupProductProductDto> products = new ArrayList<>();

        Map<Long, Boolean> map = productGroupProducts.stream()
                .collect(Collectors.toMap(
                        (item) -> item.getProductInfo().getId(),     // key로 사용할 필드 (Long)
                        ProductGroupProduct::getVisible                                // value로 사용할 필드 (Boolean)
                ));

        for (ProductInfo product: productInfos) {
            GroupProductProductDto temp;

            // visible 값은 true/false/null 3중 하나가 되나?
            if(!map.isEmpty() && map.containsKey(product.getId())) {
                temp = GroupProductProductDto.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .price(product.getPrice())
                        .visible(map.get(product.getId()))
                        .build();
            } else {
                temp = GroupProductProductDto.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .price(product.getPrice())
                        .build();
            }

            products.add(temp);
        }

        return products;
    }
}
