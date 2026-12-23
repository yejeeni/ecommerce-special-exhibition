package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.group.dto.GroupListDto;
import com.example.shoppingmall.group.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/group")
public class GroupController {

  private final GroupService groupService;

  @GetMapping
  public String findGroups(@RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String brand,
      @RequestParam(required = false) String theme, Model model) {
    Page<GroupListDto> groups = groupService.findGroups(Math.max(page, 1), brand, theme);
    model.addAttribute("groups", groups);
    model.addAttribute("brand", brand);
    model.addAttribute("theme", theme);

    int startPage = groups.getNumber() / 10 * 10 + 1;
    int endPage = Math.min(startPage + 9, groups.getTotalPages());
    model.addAttribute("startPage", startPage);
    model.addAttribute("endPage", endPage);

    return "user/group/list";
  }

  @GetMapping("/detail/{groupId}")
  public String groupDetail(
      @PathVariable Long groupId,
      @RequestParam(defaultValue = "1") int productPage,
      Model model) {

    model.addAttribute("group", groupService.getGroup(groupId));
    // model.addAttribute("patterns", groupService.getPattern(groupId));
    model.addAttribute("products", groupService.getProduct(groupId, productPage, 60));

    return "user/group/detail";
  }
}
