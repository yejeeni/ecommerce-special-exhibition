package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.AdminGroupProductProductDto;
import com.example.shoppingmall.group.dto.AdminProductGroupInfoDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.entity.ProductGroupProduct;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.group.repository.ProductGroupProductRepository;
import com.example.shoppingmall.product.entity.ProductInfo;
import com.example.shoppingmall.product.repository.ProductInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 관리자 화면용 기획전 조회 서비스 구현체.
 * 읽기 전용 트랜잭션에서 기획전 정보와 브랜드 상품 목록을 조회한다.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AdminGroupServiceImpl implements AdminGroupService {

    private final ProductGroupInfoRepository infoRepository;
    private final ProductGroupProductRepository productRepository;

    private final ProductInfoRepository productInfoRepository;  // 다른 도메인의 레포지토리

    /**
     * 기획전 기본 정보를 조회해 DTO로 변환한다.
     *
     * @param id 기획전 ID
     * @return 기획전 정보 DTO
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
    @Override
    public AdminProductGroupInfoDto selectGroup(Long id) {
        // 입력받은 id에 해당하는 기획전이 없다면 예외처리
        ProductGroupInfo entity = infoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

        return AdminProductGroupInfoDto.builder()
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

    /**
     * 기획전 브랜드에 해당하는 전체 상품을 조회하고, 기획전에 등록된 상품은 전시여부를 함께 매핑한다.
     *
     * @param groupId 기획전 ID
     * @return 상품 DTO 목록. 기획전 미등록 상품의 visible은 null이다.
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
    @Override
    public List<AdminGroupProductProductDto> selectProducts(Long groupId) {

        ProductGroupInfo group = infoRepository.findById(groupId).orElseThrow(
                () -> new BusinessException(ErrorCode.GROUP_NOT_FOUND)
        );

        List<ProductInfo> productInfos = productInfoRepository.findAllByBrand(group.getBrand());
        List<ProductGroupProduct> productGroupProducts = productRepository.findAllByProductGroupInfo(group);

        List<AdminGroupProductProductDto> products = new ArrayList<>();

        Map<Long, Boolean> map = productGroupProducts.stream()
                .collect(Collectors.toMap(
                        (item) -> item.getProductInfo().getId(),     // key로 사용할 필드 (Long)
                        ProductGroupProduct::getVisible                                // value로 사용할 필드 (Boolean)
                ));

        for (ProductInfo product: productInfos) {
            AdminGroupProductProductDto temp;

            // visible 값은 true/false/null 3중 하나가 되나?
            if(!map.isEmpty() && map.containsKey(product.getId())) {
                temp = AdminGroupProductProductDto.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .price(product.getPrice())
                        .visible(map.get(product.getId()))
                        .build();
            } else {
                temp = AdminGroupProductProductDto.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .price(product.getPrice())
                        .build();
            }

            products.add(temp);
        }

        return products;
    }

    @Override
    public Page<ProductGroupInfo> selectPage(int page, int pageSize) {

        PageRequest pageable = PageRequest.of(page-1, pageSize, Sort.by("id").descending());
        Page<ProductGroupInfo> pages = infoRepository.findAll(pageable);

        return pages;
    }
}
