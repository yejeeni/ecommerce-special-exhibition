package com.example.shoppingmall.group.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.GroupListDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.group.repository.ProductGroupProductRepository;
import com.example.shoppingmall.product.entity.ProductInfo;
import com.example.shoppingmall.product.repository.ProductInfoRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GroupService {

  private static final int PAGE_SIZE = 12;

  private final ProductGroupInfoRepository infoRepository;
  private final ProductGroupProductRepository productRepository;
  private final ProductInfoRepository productInfoRepository;

  public Page<GroupListDto> findGroups(int page, String brand, String theme) {
    LocalDate today = LocalDate.now();
    PageRequest pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("startDate").descending());

    return infoRepository.findDisplayedGroups(today, brand, theme, pageable)
        .map(GroupListDto::new);
  }

  public ProductGroupInfo getGroup(Long groupId) {
    ProductGroupInfo group = infoRepository.findById(groupId)
        .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

    if (!Boolean.TRUE.equals(group.getVisible())) {
      throw new BusinessException(ErrorCode.GROUP_NOT_VISIBLE);
    }

    return group;
  }

  public @Nullable Object getPattern(Long groupId) {
    return null;
  }

  public Page<ProductInfo> getProduct(Long groupId, int productPage, int pageSize) {
    ProductGroupInfo group = infoRepository.findById(groupId)
        .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));
    if (!Boolean.TRUE.equals(group.getVisible())) {
      throw new BusinessException(ErrorCode.GROUP_NOT_VISIBLE);
    }

    PageRequest pageable = PageRequest.of(productPage - 1, pageSize, Sort.by("productInfo.name"));
    return productInfoRepository.findVisibleProductsByGroupId(groupId, pageable);
  }
}
