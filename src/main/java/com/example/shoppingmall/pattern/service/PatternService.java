package com.example.shoppingmall.pattern.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.pattern.dto.PatternInfoDto;
import com.example.shoppingmall.pattern.dto.SavePatternInfoRequest;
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
   * 상단 패턴 저장 화면에서 추가한 패턴은 등록
   * <p>
   * 전시여부를 바꾼 기존 패턴은 수정
   * <p>
   * 삭제는 상세가 패턴을 FK로 참조해서 상세 먼저 삭제 후 패턴 삭제
   */
  @Transactional
  public void savePatterns(Long groupId, SavePatternInfoRequest request) {
    ProductGroupInfo groupInfo = productGroupInfoRepository.findById(groupId)
        .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

    // 등록
    for (SavePatternInfoRequest.Create create : request.getCreated()) {
      ProductPatternInfo patternInfo = ProductPatternInfo.builder()
          .productGroupInfo(groupInfo)
          .type(create.getType())
          .sortOrder(create.getSortOrder())
          .visible(create.getVisible())
          .build();
      productPatternInfoRepository.save(patternInfo);
    }

    // 수정
    for (SavePatternInfoRequest.Update update : request.getUpdated()) {
      ProductPatternInfo patternInfo = productPatternInfoRepository.findById(update.getId())
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_NOT_FOUND));
      patternInfo.changeVisible(update.getVisible());
    }

    // 삭제
    for (Long id : request.getDeletedIds()) {
      ProductPatternInfo patternInfo = productPatternInfoRepository.findById(id)
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_NOT_FOUND));

      // 상세가 패턴을 FK로 참조해서 상세 먼저 삭제 후 패턴 삭제
      productPatternDetailRepository.deleteAll(productPatternDetailRepository.findByProductPatternInfoId(id));
      productPatternInfoRepository.delete(patternInfo);
    }
  }

  /**
   * groupId의 기획전 상단 패턴 정보 목록 패턴순서 오름차순으로 정렬
   *
   * @param groupId
   * @return
   */
  public List<PatternInfoDto> findPatternInfos(Long groupId) {
    return productPatternInfoRepository.findByProductGroupInfoIdOrderBySortOrderAsc(groupId).stream()
        .map(PatternInfoDto::new)
        .toList();
  }
}
