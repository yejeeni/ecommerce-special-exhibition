package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.group.dto.GroupListDto;
import com.example.shoppingmall.group.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 사용자 기획전 화면 컨트롤러
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/group")
public class GroupController {

  private final GroupService groupService;

  /**
   * 기획전 목록
   */
  @GetMapping
  public String findGroups(@RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String brand,
      @RequestParam(required = false) String theme, Model model) {
    Page<GroupListDto> groups = groupService.findGroups(Math.max(page, 1), brand, theme); // 0 이하로 오면 1페이지
    model.addAttribute("groups", groups);
    model.addAttribute("brand", brand);
    model.addAttribute("theme", theme);

    // 페이지 번호 10개씩 묶기
    int startPage = groups.getNumber() / 10 * 10 + 1;
    int endPage = Math.min(startPage + 9, groups.getTotalPages());
    model.addAttribute("startPage", startPage);
    model.addAttribute("endPage", endPage);

    return "user/group/list";
  }
}
