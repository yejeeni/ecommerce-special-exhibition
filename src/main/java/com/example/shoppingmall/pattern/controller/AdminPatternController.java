package com.example.shoppingmall.pattern.controller;

import com.example.shoppingmall.group.dto.AdminProductGroupInfoDto;
import com.example.shoppingmall.group.service.AdminGroupService;
import com.example.shoppingmall.pattern.dto.PatternDetailDto;
import com.example.shoppingmall.pattern.dto.PatternInfoDto;
import com.example.shoppingmall.pattern.dto.PatternInfoForm;
import com.example.shoppingmall.pattern.entity.PatternType;
import com.example.shoppingmall.pattern.service.AdminPatternService;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 관리자 기획전 패턴 컨트롤러
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/group")
public class AdminPatternController {

  private final AdminPatternService adminPatternService;
  private final AdminGroupService adminGroupService;

  /**
   * 상단 패턴 관리 페이지 (목록 조회, 추가/수정/삭제 후 저장)
   *
   * @param model
   * @return
   */
  @GetMapping("/{groupId}/patterns/edit")
  public String patternForm(@PathVariable Long groupId, Model model
                            , @RequestParam(required = false) Boolean isCreateMode) {
    AdminProductGroupInfoDto group = adminGroupService.selectGroup(groupId);
    model.addAttribute("group", group);

    // 상단 패턴 목록
    List<PatternInfoDto> patternInfos = adminPatternService.findPatternInfos(groupId);
    model.addAttribute("patternInfos", patternInfos);

    // 패턴 타입 select 옵션
    model.addAttribute("patternTypes", PatternType.values());

    // 패턴 상세 목록
    List<PatternDetailDto> patternDetails = adminPatternService.findPatternDetails(groupId);
    model.addAttribute("patternDetails", patternDetails);

    // 폼 초기화
    PatternInfoForm form = new PatternInfoForm();
    model.addAttribute("patternInfoForm", form);

    return "admin/pattern/form";
  }
}
