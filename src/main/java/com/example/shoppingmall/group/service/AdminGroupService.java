package com.example.shoppingmall.group.service;


import com.example.shoppingmall.group.dto.GroupProductProductDto;
import com.example.shoppingmall.group.dto.ProductGroupInfoDto;
import com.example.shoppingmall.group.entity.ProductGroupInfo;
import com.example.shoppingmall.product.entity.ProductInfo;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 관리자 화면용 기획전 조회 서비스.
 * 기획전 기본 정보와 상품 선택 화면에 필요한 상품 목록을 제공한다.
 */
public interface AdminGroupService {
    /**
     * 기획전 기본 정보를 조회한다.
     *
     * @param id 기획전 ID
     * @return 기획전 정보 DTO
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
    ProductGroupInfoDto selectGroup(Long id);

    /**
     * 기획전 브랜드에 속한 상품 목록과 기획전 매핑 정보를 조회한다.
     *
     * @param groupId 기획전 ID
     * @return 상품 DTO 목록. 매핑된 상품은 visible 값이 true/false이고, 미매핑 상품은 null이다.
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
    List<GroupProductProductDto> selectProducts(Long groupId);

    Page<ProductGroupInfo> selectPage(int page, int pageSize);
}
