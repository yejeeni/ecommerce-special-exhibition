package com.example.shoppingmall.group.repository;

import com.example.shoppingmall.group.entity.ProductGroupInfo;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 기획전 기본 정보에 대한 JPA 리포지토리.
 */
public interface ProductGroupInfoRepository extends JpaRepository<ProductGroupInfo, Long> {

  /**
   * 전시 중이고, 시작일 <= 오늘 <= 종료일, 최근 시작한 순
   *
   * @param today1 시작일
   * @param today2 종료일
   * @return
   */
  List<ProductGroupInfo> findByVisibleTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDesc(
      LocalDate today1, LocalDate today2);

}
