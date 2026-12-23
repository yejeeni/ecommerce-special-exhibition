package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.group.service.UserGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;

@Controller
@RequiredArgsConstructor
@RequestMapping("/group")
public class UserGroupController {

    private final UserGroupService groupService;

    @GetMapping("/detail/{groupId}")
    public String groupDetail(
            Locale locale, Model model,
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "1") int productPage
    ) {

        model.addAttribute("group", groupService.getGroup(groupId));
//        model.addAttribute("patterns", groupService.getPattern(groupId));
        model.addAttribute("products", groupService.getProduct(groupId, productPage, 60));

        return "user/group/detail";
    }
}
