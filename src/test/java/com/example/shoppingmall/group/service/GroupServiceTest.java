package com.example.shoppingmall.group.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.shoppingmall.group.dto.GroupListDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사용자 기획전 목록 조회(findGroupList) 통합 테스트
 * <p>
 * 로컬 DB에 기존 기획전 데이터가 있을 수 있어서, 테스트에서 만든 기획전만 골라서 검증
 */
@SpringBootTest
@Transactional
class GroupServiceTest {

  @Autowired
  GroupService groupService;
  @Autowired
  ProductGroupInfoRepository productGroupInfoRepository;
  @Autowired
  EntityManager em;

  // 기준일 (오늘이라고 가정)
  private static final LocalDate TODAY = LocalDate.now();
  // 기존 DB 데이터와 섞이지 않게 테스트에서만 쓰는 브랜드
  private static final String TEST_BRAND = "테스트전용브랜드";

  @Test
  public void 전시중이고_기간안인_기획전만_조회() throws Exception {
    //Given
    ProductGroupInfo inPeriod = createGroup("기간안", TODAY.minusDays(5), TODAY.plusDays(5), true);
    ProductGroupInfo future = createGroup("시작전", TODAY.plusDays(1), TODAY.plusDays(10), true);
    ProductGroupInfo past = createGroup("종료됨", TODAY.minusDays(10), TODAY.minusDays(1), true);
    ProductGroupInfo hidden = createGroup("미전시", TODAY.minusDays(5), TODAY.plusDays(5), false);
    flushAndClear();

    //When
    List<GroupListDto> result = groupService.findGroups(1, TEST_BRAND, null).getContent();

    //Then
    List<Long> resultIds = createdIds(result, inPeriod, future, past, hidden);
    assertEquals(List.of(inPeriod.getId()), resultIds, "전시중이고 오늘이 기간 안인 기획전만 조회되어야 한다.");
  }

  @Test
  public void 시작일과_종료일이_오늘이면_조회() throws Exception {
    //Given
    ProductGroupInfo startToday = createGroup("오늘시작", TODAY, TODAY.plusDays(5), true);
    ProductGroupInfo endToday = createGroup("오늘종료", TODAY.minusDays(5), TODAY, true);
    flushAndClear();

    //When
    List<GroupListDto> result = groupService.findGroups(1, TEST_BRAND, null).getContent();

    //Then
    List<Long> resultIds = createdIds(result, startToday, endToday);
    assertEquals(2, resultIds.size(), "시작일, 종료일 당일도 전시 기간에 포함되어야 한다.");
  }

  @Test
  public void 최근_시작한_순으로_조회() throws Exception {
    //Given
    ProductGroupInfo older = createGroup("먼저시작", TODAY.minusDays(10), TODAY.plusDays(5), true);
    ProductGroupInfo newer = createGroup("나중시작", TODAY.minusDays(1), TODAY.plusDays(5), true);
    flushAndClear();

    //When
    List<GroupListDto> result = groupService.findGroups(1, TEST_BRAND, null).getContent();

    //Then
    List<Long> resultIds = createdIds(result, older, newer);
    assertEquals(List.of(newer.getId(), older.getId()), resultIds, "시작일이 늦은 기획전이 먼저 나와야 한다.");
  }

  @Test
  public void 조회_결과가_DTO로_변환() throws Exception {
    //Given
    ProductGroupInfo group = createGroup("변환확인", TODAY.minusDays(1), TODAY.plusDays(1), true);
    flushAndClear();

    //When
    List<GroupListDto> result = groupService.findGroups(1, TEST_BRAND, null).getContent();

    //Then
    GroupListDto dto = result.stream()
        .filter(d -> d.getId().equals(group.getId()))
        .findFirst()
        .orElseThrow();
    assertEquals("변환확인", dto.getName());
    assertEquals(TODAY.minusDays(1), dto.getStartDate());
    assertEquals(TODAY.plusDays(1), dto.getEndDate());
  }

  private ProductGroupInfo createGroup(String name, LocalDate startDate, LocalDate endDate, boolean visible) {
    ProductGroupInfo group = ProductGroupInfo.builder()
        .brand(TEST_BRAND)
        .name(name)
        .startDate(startDate)
        .endDate(endDate)
        .visible(visible)
        .build();
    return productGroupInfoRepository.save(group);
  }

  /**
   * 조회 결과에서 테스트에서 만든 기획전 id만 순서대로 꺼냄 (기존 DB 데이터 제외)
   */
  private List<Long> createdIds(List<GroupListDto> result, ProductGroupInfo... created) {
    List<Long> createdIds = Arrays.stream(created).map(ProductGroupInfo::getId).toList();
    return result.stream()
        .map(GroupListDto::getId)
        .filter(createdIds::contains)
        .toList();
  }

  private void flushAndClear() {
    em.flush();
    em.clear();
  }
}
