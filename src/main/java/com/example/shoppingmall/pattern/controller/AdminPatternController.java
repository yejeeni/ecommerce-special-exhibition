package com.example.shoppingmall.pattern.controller;

import com.example.shoppingmall.pattern.dto.PatternInfoDto;
import com.example.shoppingmall.pattern.dto.PatternInfoForm;
import com.example.shoppingmall.pattern.entity.PatternType;
import com.example.shoppingmall.pattern.service.PatternService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/pattern")
public class AdminPatternController {

  private static final Long GROUP_ID = 1L; // TODO 나중에 기획전 검색으로 변경하기

  private final PatternService patternService;

  /**
   * 상단 패턴 등록 페이지
   * @param model
   * @return
   */
  @GetMapping("/form")
  public String registerForm(Model model) {
    // 상단 패턴 목록
    List<PatternInfoDto> patternInfos = patternService.findPatternInfos(GROUP_ID);
    model.addAttribute("patternInfos", patternInfos);

    // 패턴 타입 select 옵션
    model.addAttribute("patternTypes", PatternType.values());

    // 폼 초기화
    PatternInfoForm form = new PatternInfoForm();
    form.setVisible(true); // 기본값 전시
    model.addAttribute("patternInfoForm", form);

    return "admin/pattern/form";
  }

  /**
   * 상단 패턴 등록
   * @param form
   * @return
   * TODO 나중에 재설정해야함
   */
  @PostMapping("/save")
  public String register(PatternInfoForm form) {
    patternService.savePattern(GROUP_ID, form.getType(), form.getSortOrder(), form.getVisible());
    return "redirect:/admin/pattern/form";
  }

}
