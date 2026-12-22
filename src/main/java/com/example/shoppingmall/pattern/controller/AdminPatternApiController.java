package com.example.shoppingmall.pattern.controller;

import com.example.shoppingmall.pattern.dto.AdminPatternSaveDto;
import com.example.shoppingmall.pattern.service.AdminPatternService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 관리자 기획전 패턴 API 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/group")
public class AdminPatternApiController {

  private final AdminPatternService adminPatternService;

  /**
   * 기획전 상단 패턴 저장 (추가한 패턴 등록, 전시여부 수정, 삭제한 패턴 삭제)
   */
  @PostMapping("/{groupId}/patterns")
  public void savePatterns(@PathVariable Long groupId, @ModelAttribute @Valid AdminPatternSaveDto request) {
    adminPatternService.savePatterns(groupId, request);
  }
}
