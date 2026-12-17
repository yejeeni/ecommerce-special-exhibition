package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import com.example.shoppingmall.group.dto.ProductGroupInfoDto;
import com.example.shoppingmall.group.service.AdminGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/group/")
public class AdminGroupController {

    private final AdminGroupService groupService;

    /**
     * 기획전을 생성/수정하기 위한 페이지로 안내한다.
     *
     * @param locale
     * @param model
     * @return
     */
    @GetMapping("form")
    public String groupForm(Locale locale, Model model, @RequestParam(value = "id", required = false) String id) {
        // id값을 입력받았으면 기존 값 들고오기
        if (id != null && !id.isBlank()) {
            ProductGroupInfoDto dto = groupService.selectGroup(id);
            model.addAttribute("dto", dto);
        }
        return "admin/group/form";
    }

    @GetMapping("detail")
    public String groupDetail(Locale locale, Model model, @RequestParam String id) {
        boolean isNumberic = id.matches("\\d+");
        if(!isNumberic) {
            throw new BusinessException(ErrorCode.IS_NOT_NUMBER);
        }


        return "admin/group/detail";
    }
}
