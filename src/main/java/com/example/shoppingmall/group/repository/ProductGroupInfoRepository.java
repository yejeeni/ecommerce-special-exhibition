package com.example.shoppingmall.group.repository;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 기획전 기본 정보에 대한 JPA 리포지토리.
 */
public interface ProductGroupInfoRepository extends JpaRepository<ProductGroupInfo, Long> {

  /**
   * 사용자에게 보여줄 기획전 조회
   *
   * @param today    오늘날짜 (기준으로 전시 중인 것만)
   * @param brand    브랜드 필터 조건 (조건이 '모든'이면 빈 문자열임)
   * @param theme    테마 필터 조건 (조건이 '모든'이면 빈 문자열임)
   * @param pageable
   * @return
   */
  @Query("select g from ProductGroupInfo g"
      + " where g.visible = true"
      + " and g.startDate <= :today and g.endDate >= :today"
      + " and (:brand is null or g.brand = :brand)"
      + " and (:theme is null or g.theme = :theme)")
  Page<ProductGroupInfo> findDisplayedGroups(@Param("today") LocalDate today, @Param("brand") String brand, @Param("theme") String theme,
      Pageable pageable);
}
