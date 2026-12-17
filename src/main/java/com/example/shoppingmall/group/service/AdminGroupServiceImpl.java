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

    private ProductGroupInfoRepository InfoRepository;
    private ProductGroupProductRepository ProductRepository;

    @Override
    public ProductGroupInfoDto selectGroup(String id) {

        // 1. id각 숫자가 아니면 error 반환
        boolean isNumberic = id.matches("\\d+");
        if(!isNumberic) {
            log.error("group의 id 값으로 숫자외의 입력이 들어옴: " + id);
            throw new BusinessException(ErrorCode.IS_NOT_NUMBER);
        }

        // 검색 -> 입력받은 id에 해당하는 기획전이 없다면 예외처리
        ProductGroupInfo entity = InfoRepository.findById(Long.parseLong(id)).orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));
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
