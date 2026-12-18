package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.group.dto.GroupProductGroupDto;
import com.example.shoppingmall.group.dto.GroupProductProductDto;
import com.example.shoppingmall.group.dto.ProductGroupInfoDto;
import com.example.shoppingmall.group.service.AdminGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/group")
public class AdminGroupController {

    private final AdminGroupService groupService;

    /**
     * 기획전을 생성/수정하기 위한 페이지로 안내한다.
     *
     * @param locale
     * @param model
     * @return
     */
    @GetMapping("/form")
    public String groupForm(Locale locale, Model model, @RequestParam(value = "id", required = false) Long id) {
        // id값을 입력받았으면 기존 값 들고오기
        if (id != null) {
            ProductGroupInfoDto dto = groupService.selectGroup(id);
            model.addAttribute("dto", dto);
        }
        return "admin/group/form";
    }

    @GetMapping("/productForm")
    public String groupProduct(Locale locale, Model model, @RequestParam Long groupId) {

        ProductGroupInfoDto groupInfo = groupService.selectGroup(groupId);
        GroupProductGroupDto group = GroupProductGroupDto.builder()
                .id(groupInfo.getId())
                .brand(groupInfo.getBrand())
                .discountRate(groupInfo.getDiscountRate())
                .build();

        List<GroupProductProductDto> products = groupService.selectProducts(groupId);

        model.addAttribute("group", group);
        model.addAttribute("products", products);

        return "admin/group/productForm";
    }

    @GetMapping("/detail")
    public String groupDetail(Locale locale, Model model, @RequestParam Long id) {
        return "admin/group/detail";
    }
}
