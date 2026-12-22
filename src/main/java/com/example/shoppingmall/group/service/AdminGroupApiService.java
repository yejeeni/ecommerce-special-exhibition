package com.example.shoppingmall.group.service;

import com.example.shoppingmall.group.dto.AdminGroupInfoRequestDto;
import com.example.shoppingmall.group.dto.AdminSaveProductsDto;
import org.springframework.web.multipart.MultipartFile;

/**
 * 관리자 기획전 쓰기 서비스.
 * 기획전 생성·수정과 기획전 상품 변경분 저장을 담당한다.
 */
public interface AdminGroupApiService {
    /**
     * 기획전을 저장한다.
     *
     * @param dto   기획전 생성 요청 정보
     * @param image 기획전 대표 이미지
     * @return 저장된 기획전 ID
     */
    Long saveGroup(AdminGroupInfoRequestDto dto, MultipartFile image);

    /**
     * 기획전 정보를 수정한다.
     *
     * @param id    수정할 기획전 ID
     * @param dto   기획전 수정 요청 정보
     * @param image 교체할 대표 이미지
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
    void updateGroup(Long id, AdminGroupInfoRequestDto dto, MultipartFile image);

    /**
     * 기획전 상품 변경분을 반영한다.
     *
     * @param groupId 기획전 ID
     * @param dto     추가·수정·삭제할 상품 목록
     * @throws BusinessException 요청 값, 상품, 브랜드, 매핑 상태가 올바르지 않거나 저장에 실패한 경우
     */
    void saveProducts(Long groupId, AdminSaveProductsDto dto);
}
