package com.example.shoppingmall.pattern.controller;

import com.example.shoppingmall.pattern.dto.SavePatternInfoRequest;
import com.example.shoppingmall.pattern.service.PatternService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 관리자 기획전 API 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/pattern")
public class AdminPatternApiController {

  private final PatternService patternService;

  /**
   * 기획전 상단 패턴 저장 (추가한 패턴 등록, 전시여부 수정, 삭제한 패턴 삭제)
   */
  @PostMapping
  public void savePatterns(@RequestParam Long groupId, @RequestBody @Valid SavePatternInfoRequest request) {
    patternService.savePatterns(groupId, request);
  }
}
