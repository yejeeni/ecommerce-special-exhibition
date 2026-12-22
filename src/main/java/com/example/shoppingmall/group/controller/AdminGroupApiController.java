package com.example.shoppingmall.group.controller;

import com.example.shoppingmall.global.common.Result;
import com.example.shoppingmall.group.dto.AdminGroupInfoRequestDto;
import com.example.shoppingmall.group.dto.AdminSaveProductsDto;
import com.example.shoppingmall.group.service.AdminGroupApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 관리자 기획전 REST API 컨트롤러.
 * 기획전 생성·수정과 기획전 상품 변경분 저장을 처리한다.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/group")
public class AdminGroupApiController {

    private final AdminGroupApiService groupService;

    /**
     * 새 기획전을 저장한다.
     *
     * @param dto   기획전 생성 요청 정보
     * @param image 기획전 대표 이미지. 없으면 null일 수 있다.
     * @return 저장된 기획전 ID
     */
    @PostMapping
    public ResponseEntity<Result<Long>> saveGroup(
        @ModelAttribute AdminGroupInfoRequestDto dto,
        @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        Long id = groupService.saveGroup(dto, image);
        return ResponseEntity.ok(new Result<>(id));
    }

    /**
     * 기존 기획전을 수정한다.
     *
     * @param id    수정할 기획전 ID
     * @param dto   기획전 수정 요청 정보
     * @param image 교체할 대표 이미지. 비어 있으면 기존 이미지를 유지한다.
     * @throws BusinessException 기획전이 존재하지 않을 경우
     */
    @PutMapping("/{id}")
    public ResponseEntity<Result<Long>> modifyGroup(
            @PathVariable("id") Long id,
            @ModelAttribute AdminGroupInfoRequestDto dto,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        groupService.updateGroup(id, dto, image);
        return ResponseEntity.ok(new Result<>(id));
    }

    /**
     * 기획전에 연결된 상품의 변경분을 저장한다.
     *
     * @param groupId 기획전 ID
     * @param dto     추가·수정·삭제할 상품 목록
     * @throws BusinessException 요청 값, 상품, 브랜드, 매핑 상태가 올바르지 않거나 저장에 실패한 경우
     */
    @PutMapping("/{groupId}/products")
    public ResponseEntity<Result<Void>> saveProducts(
            @PathVariable Long groupId,
            @RequestBody AdminSaveProductsDto dto
    ) {
        groupService.saveProducts(groupId, dto);
        return ResponseEntity.ok(new Result<>(null));
    }
}
