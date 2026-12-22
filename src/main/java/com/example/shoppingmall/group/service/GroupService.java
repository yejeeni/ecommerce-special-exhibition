package com.example.shoppingmall.group.service;

import com.example.shoppingmall.group.dto.GroupListDto;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사용자 기획전 서비스
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GroupService {

  private final ProductGroupInfoRepository infoRepository;

  /**
   * 기획전 목록 조회
   */
  public List<GroupListDto> findGroups() {
    LocalDate today = LocalDate.now();

    return infoRepository.findByVisibleTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDesc(
            today, today).stream()
        .map(GroupListDto::new)
        .toList();
  }
}
