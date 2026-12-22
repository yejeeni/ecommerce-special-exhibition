package com.example.shoppingmall.pattern.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import com.example.shoppingmall.pattern.dto.AdminPatternSaveDto;
import com.example.shoppingmall.pattern.entity.ProductPatternDetail;
import com.example.shoppingmall.pattern.entity.ProductPatternInfo;
import com.example.shoppingmall.pattern.repository.ProductPatternDetailRepository;
import com.example.shoppingmall.pattern.repository.ProductPatternInfoRepository;
import jakarta.persistence.EntityManager;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 상단 패턴 저장(savePatterns) 통합 테스트
 */
@SpringBootTest
@Transactional
class AdminPatternServiceTest {

  @TempDir
  static Path uploadDir; // 테스트용 임시 업로드 폴더

  /**
   * 스프링 컨텍스트가 뜰 때 file.upload-dir을 임시 폴더 경로로 덮어쓰게 함<p> FileService가 이 경로에 파일 저장
   */
  @DynamicPropertySource // 실행 시점에 동적으로 프로퍼티를 주입
  static void uploadDirProperties(DynamicPropertyRegistry registry) {
    registry.add("file.upload-dir", () -> uploadDir.toString());
  }

  @Autowired
  AdminPatternService adminPatternService;
  @Autowired
  ProductGroupInfoRepository productGroupInfoRepository;
  @Autowired
  ProductPatternInfoRepository productPatternInfoRepository;
  @Autowired
  ProductPatternDetailRepository productPatternDetailRepository;
  @Autowired
  EntityManager em;

  @Test
  public void 패턴_등록() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getCreated().add(patternCreate("img1", 1, false)); // 상세 없이 등록하므로 미전시 (전시 패턴은 상세 개수 검사 대상)

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear();

    //Then
    List<ProductPatternInfo> patterns = productPatternInfoRepository.findByProductGroupInfoIdOrderBySortOrderAsc(group.getId());
    assertEquals(1, patterns.size(), "기획전에 패턴이 1개 등록되어야 한다.");
    assertEquals("img1", patterns.get(0).getType());
    assertEquals(1, patterns.get(0).getSortOrder());
    assertFalse(patterns.get(0).getVisible());
  }

  @Test
  public void 새_패턴과_상세_같이_등록() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();

    AdminPatternSaveDto.Create create = patternCreate("img1", 1, true);
    create.getDetails().add(detailCreate(null, "img", imageFile("a.jpg"), null, null));
    create.getDetails().add(detailCreate(null, "img", imageFile("b.jpg"), null, null));

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getCreated().add(create);

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear();

    //Then
    ProductPatternInfo pattern = productPatternInfoRepository.findByProductGroupInfoIdOrderBySortOrderAsc(group.getId()).get(0);
    List<ProductPatternDetail> details = productPatternDetailRepository.findByProductPatternInfoId(pattern.getId());
    assertEquals(2, details.size(), "새 패턴에 상세가 2개 등록되어야 한다.");
  }

  @Test
  public void 패턴_전시여부_수정() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();
    ProductPatternInfo pattern = createPattern(group, "text", 1);

    AdminPatternSaveDto.Update update = new AdminPatternSaveDto.Update();
    update.setId(pattern.getId());
    update.setVisible(false);

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getUpdated().add(update);

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear();

    //Then
    ProductPatternInfo findPattern = productPatternInfoRepository.findById(pattern.getId()).get();
    assertFalse(findPattern.getVisible(), "패턴 전시여부가 false로 바뀌어야 한다.");
  }

  @Test
  public void 기존_패턴에_상세_등록() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();
    ProductPatternInfo pattern = createPattern(group, "text", 1);

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getCreatedDetails().add(detailCreate(pattern.getId(), "text", null, "설명", null));

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear();

    //Then
    List<ProductPatternDetail> details = productPatternDetailRepository.findByProductPatternInfoId(pattern.getId());
    assertEquals(1, details.size(), "기존 패턴에 상세가 1개 등록되어야 한다.");
    assertEquals("text", details.get(0).getType());
    assertEquals("설명", details.get(0).getDescription());
  }

  @Test
  public void 상세_수정() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();
    ProductPatternInfo pattern = createPattern(group, "img1", 1, false); // 상세 수정만 확인하므로 개수 검사 안 받는 미전시 패턴
    ProductPatternDetail detail = createDetail(pattern, "img", "old.jpg");

    AdminPatternSaveDto.DetailUpdate detailUpdate = new AdminPatternSaveDto.DetailUpdate();
    detailUpdate.setId(detail.getId());
    detailUpdate.setType("text");
    detailUpdate.setDescription("새 설명");
    detailUpdate.setVisible(false);

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getUpdatedDetails().add(detailUpdate);

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear();

    //Then
    ProductPatternDetail findDetail = productPatternDetailRepository.findById(detail.getId()).get();
    assertEquals("text", findDetail.getType(), "상세타입이 바뀌어야 한다.");
    assertEquals("old.jpg", findDetail.getImage(), "새 이미지를 보내지 않으면 기존 이미지가 유지되어야 한다.");
    assertEquals("새 설명", findDetail.getDescription(), "설명이 바뀌어야 한다.");
    assertFalse(findDetail.getVisible(), "상세 전시여부가 false로 바뀌어야 한다.");
  }

  @Test
  public void 상세_삭제() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();
    ProductPatternInfo pattern = createPattern(group, "img1", 1, false); // 상세 삭제만 확인하므로 개수 검사 안 받는 미전시 패턴
    ProductPatternDetail detail1 = createDetail(pattern, "img", "a.jpg");
    ProductPatternDetail detail2 = createDetail(pattern, "img", "b.jpg");

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getDeletedDetailIds().add(detail1.getId());

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear();

    //Then
    List<ProductPatternDetail> details = productPatternDetailRepository.findByProductPatternInfoId(pattern.getId());
    assertEquals(1, details.size(), "체크한 상세 1개만 삭제되어야 한다.");
    assertEquals(detail2.getId(), details.get(0).getId());
  }

  @Test
  public void 상세가_있는_패턴_삭제() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();
    ProductPatternInfo pattern = createPattern(group, "img1", 1);
    createDetail(pattern, "img", "a.jpg");
    createDetail(pattern, "img", "b.jpg");

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getDeletedIds().add(pattern.getId());

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear(); // 상세를 먼저 지우지 않으면 여기서 FK 에러

    //Then
    assertFalse(productPatternInfoRepository.findById(pattern.getId()).isPresent(), "패턴이 삭제되어야 한다.");
    assertTrue(productPatternDetailRepository.findByProductPatternInfoId(pattern.getId()).isEmpty(), "패턴의 상세도 같이 삭제되어야 한다.");
  }

  @Test
  public void 상세_삭제와_패턴_삭제_같이_요청() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();
    ProductPatternInfo pattern = createPattern(group, "img1", 1);
    ProductPatternDetail detail1 = createDetail(pattern, "img", "a.jpg");
    createDetail(pattern, "img", "b.jpg");

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getDeletedDetailIds().add(detail1.getId()); // 상세 하나를 지운 뒤
    request.getDeletedIds().add(pattern.getId()); // 그 패턴까지 지운 경우

    //When
    adminPatternService.savePatterns(group.getId(), request);
    flushAndClear();

    //Then
    assertFalse(productPatternInfoRepository.findById(pattern.getId()).isPresent(), "패턴이 삭제되어야 한다.");
    assertTrue(productPatternDetailRepository.findByProductPatternInfoId(pattern.getId()).isEmpty(), "상세가 모두 삭제되어야 한다.");
  }

  @Test
  public void 없는_기획전_예외() throws Exception {
    //Given
    AdminPatternSaveDto request = new AdminPatternSaveDto();

    //When
    BusinessException e = assertThrows(BusinessException.class, () -> adminPatternService.savePatterns(-1L, request));

    //Then
    assertEquals(ErrorCode.GROUP_NOT_FOUND, e.getErrorCode());
  }

  @Test
  public void 없는_패턴에_상세_등록_예외() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getCreatedDetails().add(detailCreate(-1L, "text", null, "설명", null));

    //When
    BusinessException e = assertThrows(BusinessException.class, () -> adminPatternService.savePatterns(group.getId(), request));

    //Then
    assertEquals(ErrorCode.PATTERN_NOT_FOUND, e.getErrorCode());
  }

  @Test
  public void 없는_상세_수정_예외() throws Exception {
    //Given
    ProductGroupInfo group = createGroup();

    AdminPatternSaveDto.DetailUpdate detailUpdate = new AdminPatternSaveDto.DetailUpdate();
    detailUpdate.setId(-1L);
    detailUpdate.setType("text");
    detailUpdate.setVisible(true);

    AdminPatternSaveDto request = new AdminPatternSaveDto();
    request.getUpdatedDetails().add(detailUpdate);

    //When
    BusinessException e = assertThrows(BusinessException.class, () -> adminPatternService.savePatterns(group.getId(), request));

    //Then
    assertEquals(ErrorCode.PATTERN_DETAIL_NOT_FOUND, e.getErrorCode());
  }

  //==테스트 데이터 생성==//

  private ProductGroupInfo createGroup() {
    ProductGroupInfo group = ProductGroupInfo.createProductGroupInfo(null, null, "테스트기획전", null, null, null, null);
    return productGroupInfoRepository.save(group);
  }

  private ProductPatternInfo createPattern(ProductGroupInfo group, String type, int sortOrder) {
    return createPattern(group, type, sortOrder, true);
  }

  private ProductPatternInfo createPattern(ProductGroupInfo group, String type, int sortOrder, boolean visible) {
    ProductPatternInfo pattern = ProductPatternInfo.builder()
        .productGroupInfo(group)
        .type(type)
        .sortOrder(sortOrder)
        .visible(visible)
        .build();
    return productPatternInfoRepository.save(pattern);
  }

  private ProductPatternDetail createDetail(ProductPatternInfo pattern, String type, String image) {
    ProductPatternDetail detail = ProductPatternDetail.builder()
        .productPatternInfo(pattern)
        .type(type)
        .image(image)
        .visible(true)
        .build();
    return productPatternDetailRepository.save(detail);
  }

  private AdminPatternSaveDto.Create patternCreate(String type, int sortOrder, boolean visible) {
    AdminPatternSaveDto.Create create = new AdminPatternSaveDto.Create();
    create.setType(type);
    create.setSortOrder(sortOrder);
    create.setVisible(visible);
    return create;
  }

  private AdminPatternSaveDto.DetailCreate detailCreate(Long patternInfoId, String type, MultipartFile image, String description,
      String movie) {
    AdminPatternSaveDto.DetailCreate detailCreate = new AdminPatternSaveDto.DetailCreate();
    detailCreate.setPatternInfoId(patternInfoId);
    detailCreate.setType(type);
    detailCreate.setImage(image);
    detailCreate.setDescription(description);
    detailCreate.setMovie(movie);
    detailCreate.setVisible(true);
    return detailCreate;
  }

  private MultipartFile imageFile(String filename) {
    return new MockMultipartFile("image", filename, "image/jpeg", "test".getBytes());
  }

  /**
   * 쌓인 쿼리를 DB에 보내고 영속성 컨텍스트를 비움 (FK 제약, 실제 저장 값을 확인하기 위해)
   */
  private void flushAndClear() {
    em.flush();
    em.clear();
  }
}
