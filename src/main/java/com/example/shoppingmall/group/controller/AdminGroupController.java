package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.group.dto.GroupProductGroupDto;
import com.example.shoppingmall.group.dto.GroupProductProductDto;
import com.example.shoppingmall.group.dto.ProductGroupInfoDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.group.service.AdminGroupService;
import com.example.shoppingmall.product.entity.ProductInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Locale;

/**
 * 관리자 기획전 화면을 제공하는 컨트롤러.
 * 기획전 등록·수정 폼, 상품 선택 화면, 기획전 상세 화면을 렌더링한다.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/group")
public class AdminGroupController {

    private final AdminGroupService groupService;

    /**
     * 기획전 생성 또는 수정 폼을 반환한다.
     *
     * @param locale 요청 로케일
     * @param model  뷰에 전달할 모델
     * @param id     수정할 기획전 ID. null이면 신규 등록 폼을 반환한다.
     * @return 기획전 등록·수정 폼 뷰 이름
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

    /**
     * 기획전 상품 선택 화면을 반환한다.
     *
     * @param locale  요청 로케일
     * @param model   뷰에 전달할 모델
     * @param groupId 기획전 ID
     * @return 기획전 상품 등록 폼 뷰 이름
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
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

    @GetMapping("/list")
    public String adminGroupList(Locale locale, Model model,
                                 @RequestParam(required = false) Integer page,
                                 @RequestParam(required = false) Integer pageSize) {

        if (page == null || page <= 0) {
            page = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 10;
        }

        Page<ProductGroupInfo> pages = groupService.selectPage(page, pageSize);
        model.addAttribute("pages", pages);

        return "admin/group/adminList";
    }
}
