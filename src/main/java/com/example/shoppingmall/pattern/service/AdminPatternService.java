package com.example.shoppingmall.pattern.service;

import com.example.shoppingmall.global.common.file.FileService;
import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.pattern.dto.AdminPatternDetailDto;
import com.example.shoppingmall.pattern.dto.AdminPatternInfoDto;
import com.example.shoppingmall.pattern.dto.AdminPatternSaveDto;
import com.example.shoppingmall.pattern.entity.PatternType;
import com.example.shoppingmall.pattern.entity.ProductPatternDetail;
import com.example.shoppingmall.pattern.entity.ProductPatternInfo;
import com.example.shoppingmall.pattern.repository.ProductPatternDetailRepository;
import com.example.shoppingmall.pattern.repository.ProductPatternInfoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 관리자 기획전 상단 상품 패턴 서비스
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AdminPatternService {

  private final ProductGroupInfoRepository productGroupInfoRepository;
  private final ProductPatternInfoRepository productPatternInfoRepository;
  private final ProductPatternDetailRepository productPatternDetailRepository;
  private final FileService fileService;

  // 파일 이미지 저장 폴더명
  private static final String SUB_DIR = "patternDetail";
  // 유튜브 퍼가기 태그 형식: <iframe ... src="https://www.youtube.com/embed/영상ID?기타쿼리" ...></iframe>
  private static final String YOUTUBE_EMBED_TAG_REGEXP =
      "^\\s*<iframe\\s[^>]*src=\"https://www\\.youtube(?:-nocookie)?\\.com/embed/[\\w-]+(?:\\?[^\"]*)?\"[^>]*>\\s*</iframe>\\s*$";

  /**
   * 상단 패턴 저장 화면에서 추가한 패턴은 등록
   * <p>
   * 전시여부를 바꾼 기존 패턴은 수정
   * <p>
   * 삭제는 상세가 패턴을 FK로 참조해서 상세 먼저 삭제 후 패턴 삭제
   */
  @Transactional
  public void savePatterns(Long groupId, AdminPatternSaveDto request) {
    ProductGroupInfo groupInfo = productGroupInfoRepository.findById(groupId)
        .orElseThrow(() -> new BusinessException(ErrorCode.GROUP_NOT_FOUND));

    // 1. 패턴 정보 등록
    for (AdminPatternSaveDto.Create create : request.getCreated()) {
      ProductPatternInfo patternInfo = ProductPatternInfo.builder()
          .productGroupInfo(groupInfo)
          .type(create.getType())
          .sortOrder(create.getSortOrder())
          .visible(create.getVisible())
          .build();
      productPatternInfoRepository.save(patternInfo);

      // 2. 새 패턴의 상세 등록
      for (AdminPatternSaveDto.DetailCreate detailCreate : create.getDetails()) {
        saveDetail(patternInfo, detailCreate);
      }
    }

    // 3. 패턴 수정
    for (AdminPatternSaveDto.Update update : request.getUpdated()) {
      ProductPatternInfo patternInfo = productPatternInfoRepository.findById(update.getId())
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_NOT_FOUND));
      patternInfo.changeVisible(update.getVisible());
    }

    // 4. 기존 패턴에 상세 등록
    for (AdminPatternSaveDto.DetailCreate detailCreate : request.getCreatedDetails()) {
      ProductPatternInfo patternInfo = productPatternInfoRepository.findById(detailCreate.getPatternInfoId())
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_NOT_FOUND));
      saveDetail(patternInfo, detailCreate);
    }

    // 5. 상세 수정
    for (AdminPatternSaveDto.DetailUpdate detailUpdate : request.getUpdatedDetails()) {
      ProductPatternDetail detail = productPatternDetailRepository.findById(detailUpdate.getId())
          .orElseThrow(() -> new BusinessException(ErrorCode.PATTERN_DETAIL_NOT_FOUND));
      validateMovieTag(detail.getProductPatternInfo(), detailUpdate.getMovie()); // 잘못된 값이면 파일 저장 전에 중단

      String imagePath = detail.getImage();
      MultipartFile newImage = detailUpdate.getImage();
      if (newImage != null && !newImage.isEmpty()) { // 수정 작업에서 이미지가 생김
        if (imagePath != null) {
          fileService.deleteFile(imagePath); // 기존 이미지 파일 삭제
        }
        imagePath = fileService.storeFile(newImage, SUB_DIR); // 새 이미지 저장
      }

      detail.change(detailUpdate.getType(), imagePath, detailUpdate.getDescription(),
          detailUpdate.getMovie(),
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

    // 8. 전시 패턴의 활성화된 상세 개수 검사
    validDetailCount(groupId);
  }

  /**
   * 전시여부가 활성화된 패턴은 타입별로 정해진 개수만큼 상세가 전시되어야 함
   * <p>
   * 개수에 맞는지 검사
   */
  private void validDetailCount(Long groupId) {
    List<ProductPatternInfo> patternInfos = productPatternInfoRepository.findByProductGroupInfoIdOrderBySortOrderAsc(groupId);
    for (ProductPatternInfo patternInfo : patternInfos) {
      if (!patternInfo.getVisible()) {
        continue; // 미전시 패턴은 패스
      }

      List<ProductPatternDetail> details = productPatternDetailRepository.findByProductPatternInfoId(patternInfo.getId());
      long visibleDetailCount = 0; // 활성화된 디테일 수
      for (ProductPatternDetail detail : details) {
        if (detail.getVisible()) {
          visibleDetailCount++;
        }
      }

      PatternType patternType = PatternType.fromCode(patternInfo.getType());
      int requiredCount = PatternType.fromCode(patternInfo.getType()).getCount();
      if (visibleDetailCount != requiredCount) {
        throw new BusinessException(ErrorCode.PATTERN_DETAIL_MIN_COUNT_NOT_MET,
            String.format("패턴순서 %d번(%s)은 전시된 상세가 %d개여야 합니다. (현재 %d개)",
                patternInfo.getSortOrder(), patternType.getLabel(), requiredCount, visibleDetailCount));
      }
    }
  }

  /**
   * groupId의 기획전 상단 패턴 정보 목록 패턴순서 오름차순으로 정렬
   *
   * @param groupId
   * @return
   */
  public List<AdminPatternInfoDto> findPatternInfos(Long groupId) {
    return productPatternInfoRepository.findByProductGroupInfoIdOrderBySortOrderAsc(groupId).stream()
        .map(AdminPatternInfoDto::new)
        .toList();
  }

  /**
   * groupId 기획전의 패턴 상세 목록
   */
  public List<AdminPatternDetailDto> findPatternDetails(Long groupId) {
    return productPatternDetailRepository.findByProductPatternInfoProductGroupInfoIdOrderByIdAsc(groupId).stream()
        .map(AdminPatternDetailDto::new)
        .toList();
  }

  /**
   * 패턴 상세 단건 등록
   */
  private void saveDetail(ProductPatternInfo patternInfo, AdminPatternSaveDto.DetailCreate detailCreate) {
    // 동영상 퍼가기 태그 검증
    validateMovieTag(patternInfo, detailCreate.getMovie());

    // 이미지 파일이 있으면 저장
    MultipartFile image = detailCreate.getImage();
    String imagePath = null;
    if (image != null && !image.isEmpty()) {
      imagePath = fileService.storeFile(image, SUB_DIR);
    }

    ProductPatternDetail detail = ProductPatternDetail.builder()
        .productPatternInfo(patternInfo)
        .type(detailCreate.getType())
        .image(imagePath)
        .description(detailCreate.getDescription())
        .movie(detailCreate.getMovie())
        .visible(detailCreate.getVisible())
        .build();

    productPatternDetailRepository.save(detail);
  }

  /**
   * 동영상 값이 유튜브 퍼가기 태그 형식인지 검사
   * <p>
   * 어떤 패턴인지 알 수 있게 메시지에 패턴순서를 넣음
   */
  private void validateMovieTag(ProductPatternInfo patternInfo, String movie) {
    if (movie == null || movie.isEmpty() || movie.matches(YOUTUBE_EMBED_TAG_REGEXP)) {
      return;
    }
    throw new BusinessException(ErrorCode.PATTERN_DETAIL_MOVIE_URL_INVALID,
        String.format("패턴순서 %d번의 동영상은 유튜브 퍼가기 태그로 입력해주세요. (예: <iframe src=\"https://www.youtube.com/embed/...\"></iframe>)",
            patternInfo.getSortOrder()));
  }
}
