package com.example.shoppingmall.pattern.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.pattern.dto.PatternInfoDto;
import com.example.shoppingmall.pattern.entity.ProductPatternInfo;
import com.example.shoppingmall.pattern.repository.ProductPatternDetailRepository;
import com.example.shoppingmall.pattern.repository.ProductPatternInfoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 상단 상품 패턴 관련 서비스
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PatternService {

  private final ProductGroupInfoRepository productGroupInfoRepository;
  private final ProductPatternInfoRepository productPatternInfoRepository;
  private final ProductPatternDetailRepository productPatternDetailRepository;

  /**
   * 상단 패턴 저장 메서드
   * @param groupId
   * @param type
   * @param sortOrder
   * @param visible
   * @return
   */
  @Transactional
  public Long savePattern(Long groupId, String type, Integer sortOrder, Boolean visible) {
    ProductGroupInfo groupInfo = productGroupInfoRepository.findById(groupId)
        .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

    ProductPatternInfo patternInfo = ProductPatternInfo.createProductPatternInfo(groupInfo, type, sortOrder, visible);
    productPatternInfoRepository.save(patternInfo);

    return patternInfo.getId();
  }

  /**
   * groupId의 기획전 상단 패턴 정보 목록
   * 패턴순서 오름차순으로 정렬
   * @param groupId
   * @return
   */
  public List<PatternInfoDto> findPatternInfos(Long groupId) {
   return productPatternInfoRepository.findByProductGroupInfoIdOrderBySortOrderAsc(groupId).stream()
       .map(PatternInfoDto::new)
       .toList();
  }
}
