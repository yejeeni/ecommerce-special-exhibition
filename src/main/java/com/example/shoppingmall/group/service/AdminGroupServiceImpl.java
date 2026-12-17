package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.ProductGroupInfoDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.group.repository.ProductGroupProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminGroupServiceImpl implements AdminGroupService {

    private final ProductGroupInfoRepository infoRepository;
    private final ProductGroupProductRepository productRepository;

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
}
