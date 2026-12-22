package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.group.dto.GroupListDto;
import com.example.shoppingmall.group.service.GroupService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 사용자 기획전 화면 컨트롤러
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/group")
public class GroupController {

  private final GroupService groupService;

  @GetMapping
  public String findGroups(Model model) {
    List<GroupListDto> groups = groupService.findGroups();
    model.addAttribute("groups", groups);
    return "user/group/list";
  }
}
