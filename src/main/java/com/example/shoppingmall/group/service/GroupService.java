package com.example.shoppingmall.group.service;

import com.example.shoppingmall.group.dto.GroupListDto;
import com.example.shoppingmall.group.repository.ProductGroupInfoRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사용자 기획전 서비스
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GroupService {

  private static final int PAGE_SIZE = 12;

  private final ProductGroupInfoRepository infoRepository;

  /**
   * 기획전 목록 조회
   */
  public Page<GroupListDto> findGroups(int page, String brand, String theme) {
    LocalDate today = LocalDate.now();
    PageRequest pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("startDate").descending());

    return infoRepository.findDisplayedGroups(today, brand, theme, pageable)
        .map(GroupListDto::new);
  }
}
