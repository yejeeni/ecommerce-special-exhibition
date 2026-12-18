package com.example.shoppingmall.pattern.service;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.pattern.dto.PatternDetailDto;
import com.example.shoppingmall.pattern.dto.PatternInfoDto;
import com.example.shoppingmall.pattern.dto.SavePatternRequest;
import com.example.shoppingmall.pattern.entity.ProductPatternDetail;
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
  public void savePatterns(Long groupId, SavePatternRequest request) {
    ProductGroupInfo groupInfo = productGroupInfoRepository.findById(groupId)
        .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

    // 1. 패턴 정보 등록
    for (SavePatternRequest.Create create : request.getCreated()) {
      ProductPatternInfo patternInfo = ProductPatternInfo.builder()
          .productGroupInfo(groupInfo)
          .type(create.getType())
          .sortOrder(create.getSortOrder())
          .visible(create.getVisible())
          .build();
      productPatternInfoRepository.save(patternInfo);

      // 2. 새 패턴의 상세 등록
      for (SavePatternRequest.DetailCreate detailCreate : create.getDetails()) {
        saveDetail(patternInfo, detailCreate);
      }
    }

    // 3. 패턴 수정
    for (SavePatternRequest.Update update : request.getUpdated()) {
      ProductPatternInfo patternInfo = productPatternInfoRepository.findById(update.getId())
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_NOT_FOUND));
      patternInfo.changeVisible(update.getVisible());
    }

    // 4. 기존 패턴에 상세 등록
    for (SavePatternRequest.DetailCreate detailCreate : request.getCreatedDetails()) {
      ProductPatternInfo patternInfo = productPatternInfoRepository.findById(detailCreate.getPatternInfoId())
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_NOT_FOUND));
      saveDetail(patternInfo, detailCreate);
    }

    // 5. 상세 수정
    for (SavePatternRequest.DetailUpdate detailUpdate : request.getUpdatedDetails()) {
      ProductPatternDetail detail = productPatternDetailRepository.findById(detailUpdate.getId())
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_DETAIL_NOT_FOUND));
      detail.change(detailUpdate.getType(), detailUpdate.getImage(), detailUpdate.getDescription(), detailUpdate.getMovie(),
          detailUpdate.getVisible());
    }

    // 6. 상세 삭제
    for (Long detailId : request.getDeletedDetailIds()) {
      ProductPatternDetail detail = productPatternDetailRepository.findById(detailId)
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_DETAIL_NOT_FOUND));
      productPatternDetailRepository.delete(detail);
    }

    // 7. 패턴 삭제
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

  /**
   * groupId 기획전의 패턴 상세 목록
   */
  public List<PatternDetailDto> findPatternDetails(Long groupId) {
    return productPatternDetailRepository.findByProductPatternInfoProductGroupInfoIdOrderByIdAsc(groupId).stream()
        .map(PatternDetailDto::new)
        .toList();
  }

//  /**
//   * 패턴 상세 목록 조회
//   */
//  public List<ProductPatternDetail> findPatternDetail(Long infoId) {
//    return productPatternDetailRepository.findByProductPatternInfoId(infoId);
//  }

  /**
   * 패턴 상세 단건 등록
   */
  private void saveDetail(ProductPatternInfo patternInfo, SavePatternRequest.DetailCreate detailCreate) {
    ProductPatternDetail detail = ProductPatternDetail.builder()
        .productPatternInfo(patternInfo)
        .type(detailCreate.getType())
        .image(detailCreate.getImage())
        .description(detailCreate.getDescription())
        .movie(detailCreate.getMovie())
        .visible(detailCreate.getVisible())
        .build();

    productPatternDetailRepository.save(detail);
  }
}
